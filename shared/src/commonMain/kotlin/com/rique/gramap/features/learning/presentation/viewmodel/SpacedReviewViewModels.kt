package com.rique.gramap.features.learning.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.domain.model.SpacedReviewAnswerFeedback
import com.rique.gramap.features.learning.domain.model.SpacedReviewItem
import com.rique.gramap.features.learning.domain.model.SpacedReviewPolicy
import com.rique.gramap.features.learning.domain.repository.SpacedReviewRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SpacedReviewItemUi(
    val id: Long,
    val topicName: String,
    val prompt: String,
    val options: List<String>,
    val dueAtEpochMillis: Long,
)

data class SpacedReviewFeedbackUi(
    val isCorrect: Boolean,
    val correctOptionIndex: Int,
    val explanation: String,
)

data class SpacedReviewQueueState(
    val isLoading: Boolean = true,
    val items: List<SpacedReviewItemUi> = emptyList(),
    val error: LearningError? = null,
) {
    val dueCount: Int get() = items.size
}

sealed interface SpacedReviewQueueAction {
    data object RetryLoad : SpacedReviewQueueAction
}

class SpacedReviewQueueViewModel(
    private val repository: SpacedReviewRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(SpacedReviewQueueState())
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun onAction(action: SpacedReviewQueueAction) {
        when (action) {
            SpacedReviewQueueAction.RetryLoad -> load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getDueReviewItems()) {
                is Result.Success -> _state.update {
                    it.copy(
                        isLoading = false,
                        items = SpacedReviewPolicy.oldestFirst(result.data).map(SpacedReviewItem::toUi),
                    )
                }
                is Result.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }
}

data class SpacedReviewSessionState(
    val isLoading: Boolean = true,
    val items: List<SpacedReviewItemUi> = emptyList(),
    val questionIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val feedback: SpacedReviewFeedbackUi? = null,
    val isSubmitting: Boolean = false,
    val isComplete: Boolean = false,
    val error: LearningError? = null,
) {
    val currentItem: SpacedReviewItemUi? get() = items.getOrNull(questionIndex)
}

sealed interface SpacedReviewSessionAction {
    data class SelectOption(val index: Int) : SpacedReviewSessionAction
    data object ConfirmAnswer : SpacedReviewSessionAction
    data object Continue : SpacedReviewSessionAction
    data object RetryLoad : SpacedReviewSessionAction
}

class SpacedReviewSessionViewModel(
    private val repository: SpacedReviewRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(SpacedReviewSessionState())
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun onAction(action: SpacedReviewSessionAction) {
        when (action) {
            is SpacedReviewSessionAction.SelectOption -> selectOption(action.index)
            SpacedReviewSessionAction.ConfirmAnswer -> confirmAnswer()
            SpacedReviewSessionAction.Continue -> continueSession()
            SpacedReviewSessionAction.RetryLoad -> load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { SpacedReviewSessionState(isLoading = true) }
            when (val result = repository.getDueReviewItems()) {
                is Result.Success -> _state.update {
                    it.copy(
                        isLoading = false,
                        items = SpacedReviewPolicy.oldestFirst(result.data)
                            .take(SpacedReviewPolicy.SESSION_LIMIT)
                            .map(SpacedReviewItem::toUi),
                        isComplete = result.data.isEmpty(),
                    )
                }
                is Result.Failure -> _state.update {
                    it.copy(isLoading = false, error = result.error)
                }
            }
        }
    }

    private fun selectOption(index: Int) {
        val item = _state.value.currentItem ?: return
        if (_state.value.feedback != null || _state.value.isSubmitting || index !in item.options.indices) return
        _state.update { it.copy(selectedOptionIndex = index, error = null) }
    }

    private fun confirmAnswer() {
        val current = _state.value
        val item = current.currentItem ?: return
        val selected = current.selectedOptionIndex ?: return
        if (current.feedback != null || current.isSubmitting) return

        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true, error = null) }
            when (val result = repository.submitReviewAnswer(item.id, selected)) {
                is Result.Success -> _state.update {
                    it.copy(isSubmitting = false, feedback = result.data.toUi())
                }
                is Result.Failure -> _state.update {
                    it.copy(isSubmitting = false, error = result.error)
                }
            }
        }
    }

    private fun continueSession() {
        _state.update { state ->
            if (state.feedback == null || state.isSubmitting) return@update state
            if (state.questionIndex == state.items.lastIndex) {
                state.copy(isComplete = true, feedback = null, selectedOptionIndex = null)
            } else {
                state.copy(
                    questionIndex = state.questionIndex + 1,
                    feedback = null,
                    selectedOptionIndex = null,
                    error = null,
                )
            }
        }
    }

}

private fun SpacedReviewItem.toUi() = SpacedReviewItemUi(
    id = id,
    topicName = topicName,
    prompt = question.prompt,
    options = question.options,
    dueAtEpochMillis = dueAtEpochMillis,
)

private fun SpacedReviewAnswerFeedback.toUi() = SpacedReviewFeedbackUi(
    isCorrect = isCorrect,
    correctOptionIndex = correctOptionIndex,
    explanation = explanation,
)
