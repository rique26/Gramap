package com.rique.gramap.features.learning.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.domain.model.LearningHome
import com.rique.gramap.features.learning.domain.model.LessonAvailability
import com.rique.gramap.features.learning.domain.model.LessonStage
import com.rique.gramap.features.learning.domain.repository.LearningRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LessonStageUi(
    val id: String,
    val title: String,
    val theme: String,
    val availability: LessonAvailability,
    val correctAnswers: Int,
    val answeredQuestions: Int,
    val totalQuestions: Int,
)

data class LearningHomeState(
    val isLoading: Boolean = true,
    val isProfileStarted: Boolean = false,
    val displayNameDraft: String = "",
    val displayName: String? = null,
    val level: Int = 1,
    val xpTotal: Long = 0,
    val stages: List<LessonStageUi> = emptyList(),
    val continueLessonId: String? = null,
    val blockedMessage: String? = null,
    val error: LearningError? = null,
)

sealed interface LearningHomeAction {
    data class DisplayNameChanged(val value: String) : LearningHomeAction
    data object StartProfile : LearningHomeAction
    data object SaveDisplayName : LearningHomeAction
    data class SelectLockedLesson(val lessonId: String) : LearningHomeAction
    data object DismissMessage : LearningHomeAction
    data object RetryLoad : LearningHomeAction
}

class LearningHomeViewModel(
    private val repository: LearningRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(LearningHomeState())
    val state = _state.asStateFlow()

    init {
        loadHome()
    }

    fun onAction(action: LearningHomeAction) {
        when (action) {
            is LearningHomeAction.DisplayNameChanged -> _state.update { it.copy(displayNameDraft = action.value) }
            LearningHomeAction.StartProfile -> startProfile()
            LearningHomeAction.SaveDisplayName -> saveDisplayName()
            is LearningHomeAction.SelectLockedLesson -> showLockedMessage(action.lessonId)
            LearningHomeAction.DismissMessage -> _state.update { it.copy(blockedMessage = null, error = null) }
            LearningHomeAction.RetryLoad -> loadHome()
        }
    }

    private fun loadHome() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getHome()) {
                is Result.Success -> _state.update { result.data.toState() }
                is Result.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }

    private fun startProfile() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.startProfile(_state.value.displayNameDraft)) {
                is Result.Success -> loadHome()
                is Result.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }

    private fun saveDisplayName() {
        viewModelScope.launch {
            when (val result = repository.updateDisplayName(_state.value.displayNameDraft)) {
                is Result.Success -> loadHome()
                is Result.Failure -> _state.update { it.copy(error = result.error) }
            }
        }
    }

    private fun showLockedMessage(lessonId: String) {
        val selectedIndex = _state.value.stages.indexOfFirst { it.id == lessonId }
        val previous = _state.value.stages.getOrNull(selectedIndex - 1)
        val message = previous?.let { "Conclua “${it.title}” para liberar esta fase." }
            ?: "Esta fase ainda está bloqueada."
        _state.update { it.copy(blockedMessage = message, error = null) }
    }

    private fun LearningHome.toState(): LearningHomeState {
        val profile = profile
        return LearningHomeState(
            isLoading = false,
            isProfileStarted = profile != null,
            displayNameDraft = profile?.displayName.orEmpty(),
            displayName = profile?.displayName,
            level = profile?.level ?: 1,
            xpTotal = profile?.xpTotal ?: 0,
            stages = stages.map { it.toUi() },
            continueLessonId = continueLessonId,
        )
    }

    private fun LessonStage.toUi() = LessonStageUi(
        id = lesson.id,
        title = lesson.title,
        theme = lesson.theme,
        availability = availability,
        correctAnswers = correctAnswers,
        answeredQuestions = answeredQuestions,
        totalQuestions = lesson.questions.size,
    )
}
