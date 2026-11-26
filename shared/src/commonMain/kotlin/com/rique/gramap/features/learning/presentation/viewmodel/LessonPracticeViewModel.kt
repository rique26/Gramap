package com.rique.gramap.features.learning.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.domain.model.LessonAnswerFeedback
import com.rique.gramap.features.learning.domain.model.LessonResult
import com.rique.gramap.features.learning.domain.model.LessonSession
import com.rique.gramap.features.learning.domain.model.LessonAnswer
import com.rique.gramap.features.learning.domain.model.PhraseBuildingExercise
import com.rique.gramap.features.learning.domain.model.ErrorHuntExercise
import com.rique.gramap.features.learning.domain.repository.LearningRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LessonPracticeState(
    val lessonId: String,
    val isLoading: Boolean = true,
    val session: LessonSession? = null,
    val showingIntroduction: Boolean = false,
    val questionIndex: Int = 0,
    val selectedAnswer: LessonAnswer? = null,
    val feedback: LessonAnswerFeedback? = null,
    val result: LessonResult? = null,
    val error: LearningError? = null,
)

sealed interface LessonPracticeAction {
    data class SelectOption(val index: Int) : LessonPracticeAction
    data class TogglePhrasePiece(val pieceId: String) : LessonPracticeAction
    data class SelectErrorSpan(val spanId: String) : LessonPracticeAction
    data object ConfirmAnswer : LessonPracticeAction
    data object Continue : LessonPracticeAction
    data object RetryLesson : LessonPracticeAction
    data object ShowIntroduction : LessonPracticeAction
    data object ShowPractice : LessonPracticeAction
}

class LessonPracticeViewModel(
    private val repository: LearningRepository,
    private val lessonId: String,
) : ViewModel() {
    private val _state = MutableStateFlow(LessonPracticeState(lessonId = lessonId))
    val state = _state.asStateFlow()

    init {
        loadLesson()
    }

    fun onAction(action: LessonPracticeAction) {
        when (action) {
            is LessonPracticeAction.SelectOption -> selectOption(action.index)
            is LessonPracticeAction.TogglePhrasePiece -> togglePhrasePiece(action.pieceId)
            is LessonPracticeAction.SelectErrorSpan -> selectErrorSpan(action.spanId)
            LessonPracticeAction.ConfirmAnswer -> confirmAnswer()
            LessonPracticeAction.Continue -> continueLesson()
            LessonPracticeAction.RetryLesson -> loadLesson()
            LessonPracticeAction.ShowIntroduction -> _state.update {
                it.copy(showingIntroduction = it.session?.lesson?.introduction != null && !it.isLoading)
            }
            LessonPracticeAction.ShowPractice -> _state.update { it.copy(showingIntroduction = false) }
        }
    }

    private fun selectOption(index: Int) {
        val question = _state.value.session?.lesson?.questions?.getOrNull(_state.value.questionIndex) ?: return
        if (_state.value.feedback != null || question !is com.rique.gramap.features.learning.domain.model.CatalogQuestion || index !in question.options.indices) return
        _state.update { it.copy(selectedAnswer = LessonAnswer.Choice(index), error = null) }
    }

    private fun togglePhrasePiece(pieceId: String) {
        val state = _state.value
        val exercise = state.session?.lesson?.questions?.getOrNull(state.questionIndex) as? PhraseBuildingExercise ?: return
        if (state.feedback != null || state.isLoading || exercise.pieces.none { it.id == pieceId }) return
        val selected = (state.selectedAnswer as? LessonAnswer.Phrase)?.pieceIds.orEmpty()
        val next = if (pieceId in selected) selected.filterNot { it == pieceId } else selected + pieceId
        _state.update { it.copy(selectedAnswer = LessonAnswer.Phrase(next), error = null) }
    }

    private fun selectErrorSpan(spanId: String) {
        val state = _state.value
        val exercise = state.session?.lesson?.questions?.getOrNull(state.questionIndex) as? ErrorHuntExercise ?: return
        if (state.feedback != null || state.isLoading || exercise.spans.none { it.id == spanId }) return
        _state.update { it.copy(selectedAnswer = LessonAnswer.ErrorSpan(spanId), error = null) }
    }

    private fun confirmAnswer() {
        val snapshot = _state.value
        val session = snapshot.session ?: return
        val question = session.lesson.questions.getOrNull(snapshot.questionIndex) ?: return
        val selected = snapshot.selectedAnswer ?: return
        if (snapshot.feedback != null || snapshot.isLoading || snapshot.showingIntroduction) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.submitAnswer(
                lessonId = lessonId,
                attemptId = session.attemptId,
                questionId = question.id,
                answer = selected,
            )) {
                is Result.Success -> _state.update { it.copy(isLoading = false, feedback = result.data) }
                is Result.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }

    private fun continueLesson() {
        val snapshot = _state.value
        val session = snapshot.session ?: return
        if (snapshot.feedback == null || snapshot.isLoading || snapshot.showingIntroduction) return
        if (snapshot.questionIndex + 1 < session.lesson.questions.size) {
            _state.update {
                it.copy(
                    questionIndex = it.questionIndex + 1,
                    selectedAnswer = null,
                    feedback = null,
                    error = null,
                )
            }
        } else {
            finishAttempt(session)
        }
    }

    private fun loadLesson() {
        viewModelScope.launch {
            _state.update {
                it.copy(isLoading = true, session = null, feedback = null, result = null, error = null)
            }
            when (val result = repository.openLesson(lessonId)) {
                is Result.Success -> {
                    val session = result.data
                    _state.update {
                        it.copy(
                            isLoading = false,
                            session = session,
                            showingIntroduction = session.lesson.introduction != null && session.currentQuestionIndex == 0,
                            questionIndex = session.currentQuestionIndex,
                            selectedAnswer = null,
                            feedback = null,
                        )
                    }
                    if (session.currentQuestionIndex >= session.lesson.questions.size) finishAttempt(session)
                }
                is Result.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }

    private fun finishAttempt(session: LessonSession) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.completeLesson(lessonId, session.attemptId)) {
                is Result.Success -> _state.update { it.copy(isLoading = false, result = result.data) }
                is Result.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }
}
