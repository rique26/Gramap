package com.rique.gramap.features.learning.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.domain.model.LessonAvailability
import com.rique.gramap.features.learning.domain.repository.LearningRepository
import com.rique.gramap.features.learning.presentation.model.PhaseUi
import com.rique.gramap.features.learning.presentation.navigation.LearningMapRoute
import com.rique.gramap.features.learning.presentation.model.toUi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val SELECTED_STAGE_ID_KEY = "learning_map.selected_stage_id"

data class LearningMapState(
    val isLoading: Boolean = true,
    val stages: List<PhaseUi> = emptyList(),
    val worldTitle: String? = null,
    val worldTheme: String? = null,
    val isPilot: Boolean = false,
    val selectedStageId: String? = null,
    val error: LearningError? = null,
)

sealed interface LearningMapAction {
    data class SelectStage(val stageId: String) : LearningMapAction
    data object RetryLoad : LearningMapAction
}

class LearningMapViewModel(
    private val repository: LearningRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val _state = MutableStateFlow(
        LearningMapState(selectedStageId = savedStateHandle[SELECTED_STAGE_ID_KEY]),
    )
    val state = _state.asStateFlow()
    private val worldId = savedStateHandle.toRoute<LearningMapRoute>().worldId
    private var loadJob: Job? = null

    init {
        loadMap()
    }

    fun onAction(action: LearningMapAction) {
        when (action) {
            is LearningMapAction.SelectStage -> selectStage(action.stageId)
            LearningMapAction.RetryLoad -> loadMap()
        }
    }

    private fun selectStage(stageId: String) {
        if (_state.value.stages.none { it.id == stageId }) return
        savedStateHandle[SELECTED_STAGE_ID_KEY] = stageId
        _state.update { it.copy(selectedStageId = stageId) }
    }

    private fun loadMap() {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = it.stages.isEmpty(), error = null) }
            when (val result = repository.getHome()) {
                is Result.Success -> {
                    val home = result.data
                    val world = home.worlds.find { it.world.id == worldId }
                    val stages = world?.phases.orEmpty().map { it.toUi() }
                    val preferredId = _state.value.selectedStageId
                        ?.takeIf { id -> stages.any { it.id == id } }
                        ?: stages.firstOrNull { phase -> phase.lessons.any { it.id == home.continueLessonId } }?.id
                        ?: stages.firstOrNull { it.availability == LessonAvailability.CURRENT }?.id
                        ?: stages.firstOrNull { it.availability != LessonAvailability.LOCKED }?.id
                        ?: stages.firstOrNull()?.id
                    if (preferredId != null) savedStateHandle[SELECTED_STAGE_ID_KEY] = preferredId
                    _state.update {
                        it.copy(
                            isLoading = false,
                            stages = stages,
                            worldTitle = world?.world?.title,
                            worldTheme = world?.world?.theme,
                            isPilot = world?.world?.isPilot == true,
                            selectedStageId = preferredId,
                            error = null,
                        )
                    }
                }
                is Result.Failure -> _state.update {
                    it.copy(isLoading = false, error = result.error)
                }
            }
        }
    }
}
