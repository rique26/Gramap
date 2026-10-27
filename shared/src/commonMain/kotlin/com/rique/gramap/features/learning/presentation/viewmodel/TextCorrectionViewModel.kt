package com.rique.gramap.features.learning.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.domain.model.GrammarTopic
import com.rique.gramap.features.learning.domain.model.TextCorrectionError
import com.rique.gramap.features.learning.domain.model.TextCorrectionOutcome
import com.rique.gramap.features.learning.domain.model.TextCorrectionPolicy
import com.rique.gramap.features.learning.domain.model.TextCorrectionQuota
import com.rique.gramap.features.learning.domain.repository.TextCorrectionRepository
import com.rique.gramap.features.learning.domain.repository.TextCorrectionRequestIdFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GrammarCorrectionUi(
    val original: String,
    val corrected: String,
    val topicName: String,
    val explanation: String,
)

data class TextCorrectionOutcomeUi(
    val corrections: List<GrammarCorrectionUi>,
    val quota: TextCorrectionQuota,
)

data class TextCorrectionState(
    val inputText: String = "",
    val disclosureAccepted: Boolean = false,
    val isLoadingQuota: Boolean = true,
    val isSubmitting: Boolean = false,
    val quota: TextCorrectionQuota? = null,
    val outcome: TextCorrectionOutcomeUi? = null,
    val error: TextCorrectionError? = null,
) {
    val inputCharacterCount: Int get() = TextCorrectionPolicy.characterCount(inputText)
    val inputError: TextCorrectionError? get() = TextCorrectionPolicy.validateInput(inputText)
    val isQuotaExhausted: Boolean get() = quota?.isExhausted == true
    val canSubmit: Boolean
        get() = !isLoadingQuota && quota != null && !isSubmitting && !isQuotaExhausted &&
            disclosureAccepted && inputError == null
}

sealed interface TextCorrectionAction {
    data class InputChanged(val text: String) : TextCorrectionAction
    data object DisclosureToggled : TextCorrectionAction
    data object Submit : TextCorrectionAction
    data object Retry : TextCorrectionAction
    data object RetryQuotaLoad : TextCorrectionAction
    data object StartAnotherCorrection : TextCorrectionAction
}

class TextCorrectionViewModel(
    private val repository: TextCorrectionRepository,
    private val requestIdFactory: TextCorrectionRequestIdFactory,
    topics: List<GrammarTopic>,
) : ViewModel() {
    private val topicNames = topics.associate { it.id to it.name }
    private val _state = MutableStateFlow(TextCorrectionState())
    val state = _state.asStateFlow()

    /** Reused only while retrying the same in-memory attempt; never persisted or derived from text. */
    private var activeRequestId: String? = null

    init {
        loadQuota()
    }

    fun onAction(action: TextCorrectionAction) {
        when (action) {
            is TextCorrectionAction.InputChanged -> updateText(action.text)
            TextCorrectionAction.DisclosureToggled -> _state.update {
                it.copy(disclosureAccepted = !it.disclosureAccepted, error = null)
            }
            TextCorrectionAction.Submit -> submit(isRetry = false)
            TextCorrectionAction.Retry -> submit(isRetry = true)
            TextCorrectionAction.RetryQuotaLoad -> loadQuota()
            TextCorrectionAction.StartAnotherCorrection -> startAnotherCorrection()
        }
    }

    private fun loadQuota() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingQuota = true, error = null) }
            when (val result = repository.getDailyQuota()) {
                is Result.Success -> _state.update {
                    it.copy(isLoadingQuota = false, quota = result.data)
                }
                is Result.Failure -> _state.update {
                    it.copy(isLoadingQuota = false, error = result.error)
                }
            }
        }
    }

    private fun updateText(text: String) {
        if (_state.value.isSubmitting) return
        if (text != _state.value.inputText) activeRequestId = null
        _state.update {
            it.copy(
                inputText = text,
                disclosureAccepted = if (text == it.inputText) it.disclosureAccepted else false,
                outcome = null,
                error = null,
            )
        }
    }

    private fun submit(isRetry: Boolean) {
        val current = _state.value
        if (current.isSubmitting || current.isLoadingQuota || current.quota == null) return
        if (current.quota.isExhausted) {
            _state.update { it.copy(error = TextCorrectionError.DAILY_QUOTA_EXHAUSTED) }
            return
        }
        if (isRetry) {
            if (current.error == null || current.inputText.isEmpty() || !current.disclosureAccepted) return
        } else {
            if (!current.canSubmit) return
            if (current.inputError != null) {
                _state.update { it.copy(error = current.inputError) }
                return
            }
        }
        val requestId = activeRequestId ?: requestIdFactory.create().also { activeRequestId = it }
        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true, outcome = null, error = null) }
            when (val result = repository.correct(current.inputText, requestId)) {
                is Result.Success -> {
                    activeRequestId = null
                    _state.update {
                        it.copy(
                            inputText = "",
                            disclosureAccepted = false,
                            isSubmitting = false,
                            quota = result.data.quota,
                            outcome = result.data.toUi(),
                            error = null,
                        )
                    }
                }
                is Result.Failure -> _state.update {
                    it.copy(
                        isSubmitting = false,
                        quota = if (result.error == TextCorrectionError.DAILY_QUOTA_EXHAUSTED) {
                            it.quota?.copy(remainingToday = 0)
                        } else it.quota,
                        error = result.error,
                    )
                }
            }
        }
    }

    private fun startAnotherCorrection() {
        if (_state.value.isSubmitting) return
        activeRequestId = null
        _state.update {
            it.copy(
                inputText = "",
                disclosureAccepted = false,
                outcome = null,
                error = null,
            )
        }
    }

    private fun TextCorrectionOutcome.toUi() = TextCorrectionOutcomeUi(
        corrections = corrections.map { correction ->
            GrammarCorrectionUi(
                original = correction.original,
                corrected = correction.corrected,
                topicName = topicNames[correction.topicId] ?: correction.topicId,
                explanation = correction.explanation,
            )
        },
        quota = quota,
    )
}
