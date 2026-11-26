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
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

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
    val nextDueDate: LocalDate? = null,
    val error: LearningError? = null,
) {
    val dueCount: Int get() = items.size
}

sealed interface SpacedReviewQueueAction {
    data object Refresh : SpacedReviewQueueAction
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
            SpacedReviewQueueAction.Refresh -> if (!_state.value.isLoading) load()
            SpacedReviewQueueAction.RetryLoad -> load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getDueReviewItems()) {
                is Result.Success -> {
                    val items = SpacedReviewPolicy.oldestFirst(result.data).map(SpacedReviewItem::toUi)
                    val next = if (items.isEmpty()) repository.getNextReviewDueAt() else Result.Success(null)
                    when (next) {
                        is Result.Success -> _state.update {
                            it.copy(
                                isLoading = false,
                                items = items,
                                nextDueDate = next.data?.let { time ->
                                    Instant.fromEpochMilliseconds(time).toLocalDateTime(TimeZone.currentSystemDefault()).date
                                },
                            )
                        }
                        is Result.Failure -> _state.update { it.copy(isLoading = false, error = next.error) }
                    }
                }
                is Result.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }
}

sealed interface ReviewQuestionKey {
    data class Scheduled(val itemId: Long) : ReviewQuestionKey
    data class Topic(val topicId: String, val questionId: String) : ReviewQuestionKey
}

data class ReviewSessionItemUi(
    val key: ReviewQuestionKey,
    val topicName: String,
    val prompt: String,
    val options: List<String>,
)

data class SpacedReviewSessionState(
    val isLoading: Boolean = true,
    val items: List<ReviewSessionItemUi> = emptyList(),
    val topicName: String? = null,
    val correctCount: Int = 0,
    val questionIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val feedback: SpacedReviewFeedbackUi? = null,
    val isSubmitting: Boolean = false,
    val isComplete: Boolean = false,
    val error: LearningError? = null,
) {
    val currentItem: ReviewSessionItemUi? get() = items.getOrNull(questionIndex)
}

sealed interface SpacedReviewSessionAction {
    data class SelectOption(val index: Int) : SpacedReviewSessionAction
    data object ConfirmAnswer : SpacedReviewSessionAction
    data object Continue : SpacedReviewSessionAction
    data object RetryLoad : SpacedReviewSessionAction
}

class SpacedReviewSessionViewModel(
    private val repository: SpacedReviewRepository,
    private val topicId: String? = null,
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
            _state.value = SpacedReviewSessionState()
            _state.value = if (topicId == null) loadScheduledSession() else loadTopicSession(topicId)
        }
    }

    private suspend fun loadScheduledSession(): SpacedReviewSessionState =
        when (val result = repository.getDueReviewItems()) {
            is Result.Success -> SpacedReviewSessionState(
                isLoading = false,
                items = SpacedReviewPolicy.oldestFirst(result.data)
                    .take(SpacedReviewPolicy.SESSION_LIMIT)
                    .map { item ->
                        ReviewSessionItemUi(
                            key = ReviewQuestionKey.Scheduled(item.id),
                            topicName = item.topicName,
                            prompt = item.question.prompt,
                            options = item.question.options,
                        )
                    },
                isComplete = result.data.isEmpty(),
            )
            is Result.Failure -> SpacedReviewSessionState(isLoading = false, error = result.error)
        }

    private suspend fun loadTopicSession(topicId: String): SpacedReviewSessionState =
        when (val result = repository.getTopicReviewSession(topicId)) {
            is Result.Success -> SpacedReviewSessionState(
                isLoading = false,
                topicName = result.data.topic.name,
                items = result.data.questions.map { question ->
                    ReviewSessionItemUi(
                        key = ReviewQuestionKey.Topic(topicId, question.id),
                        topicName = result.data.topic.name,
                        prompt = question.prompt,
                        options = question.options,
                    )
                },
            )
            is Result.Failure -> SpacedReviewSessionState(isLoading = false, error = result.error)
        }

    private fun selectOption(index: Int) {
        val current = _state.value
        val item = current.currentItem ?: return
        if (current.isComplete || current.feedback != null || current.isSubmitting || index !in item.options.indices) return
        _state.update { it.copy(selectedOptionIndex = index, error = null) }
    }

    private fun confirmAnswer() {
        val current = _state.value
        val item = current.currentItem ?: return
        val selected = current.selectedOptionIndex ?: return
        if (current.isComplete || current.feedback != null || current.isSubmitting) return

        _state.update { it.copy(isSubmitting = true, error = null) }
        viewModelScope.launch {
            val result = when (val key = item.key) {
                is ReviewQuestionKey.Scheduled -> repository.submitReviewAnswer(key.itemId, selected)
                is ReviewQuestionKey.Topic -> repository.submitTopicReviewAnswer(key.topicId, key.questionId, selected)
            }
            when (result) {
                is Result.Success -> _state.update {
                    it.copy(
                        isSubmitting = false,
                        feedback = result.data.toUi(),
                        correctCount = if (result.data.isCorrect) it.correctCount + 1 else it.correctCount,
                    )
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
