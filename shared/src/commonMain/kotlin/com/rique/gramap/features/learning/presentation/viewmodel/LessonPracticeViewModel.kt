package com.rique.gramap.features.learning.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.domain.model.LessonAnswerFeedback
import com.rique.gramap.features.learning.domain.model.LessonResult
import com.rique.gramap.features.learning.domain.model.LessonSession
import com.rique.gramap.features.learning.domain.repository.LearningRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LessonPracticeState(
    val lessonId: String,
    val isLoading: Boolean = true,
    val session: LessonSession? = null,
    val questionIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val feedback: LessonAnswerFeedback? = null,
    val result: LessonResult? = null,
    val error: LearningError? = null,
)

sealed interface LessonPracticeAction {
    data class SelectOption(val index: Int) : LessonPracticeAction
    data object ConfirmAnswer : LessonPracticeAction
    data object Continue : LessonPracticeAction
    data object RetryLesson : LessonPracticeAction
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
            LessonPracticeAction.ConfirmAnswer -> confirmAnswer()
            LessonPracticeAction.Continue -> continueLesson()
            LessonPracticeAction.RetryLesson -> loadLesson()
        }
    }

    private fun selectOption(index: Int) {
        val question = _state.value.session?.lesson?.questions?.getOrNull(_state.value.questionIndex) ?: return
        if (_state.value.feedback != null || index !in question.options.indices) return
        _state.update { it.copy(selectedOptionIndex = index, error = null) }
    }

    private fun confirmAnswer() {
        val snapshot = _state.value
        val session = snapshot.session ?: return
        val question = session.lesson.questions.getOrNull(snapshot.questionIndex) ?: return
        val selected = snapshot.selectedOptionIndex ?: return
        if (snapshot.feedback != null || snapshot.isLoading) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.submitAnswer(
                lessonId = lessonId,
                attemptId = session.attemptId,
                questionId = question.id,
                selectedOptionIndex = selected,
            )) {
                is Result.Success -> _state.update { it.copy(isLoading = false, feedback = result.data) }
                is Result.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }

    private fun continueLesson() {
        val snapshot = _state.value
        val session = snapshot.session ?: return
        if (snapshot.feedback == null || snapshot.isLoading) return
        if (snapshot.questionIndex + 1 < session.lesson.questions.size) {
            _state.update {
                it.copy(
                    questionIndex = it.questionIndex + 1,
                    selectedOptionIndex = null,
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
                            questionIndex = session.currentQuestionIndex,
                            selectedOptionIndex = null,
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
