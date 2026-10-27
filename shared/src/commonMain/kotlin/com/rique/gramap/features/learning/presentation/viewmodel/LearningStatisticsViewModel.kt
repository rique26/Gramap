package com.rique.gramap.features.learning.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.domain.model.LearningStatistics
import com.rique.gramap.features.learning.domain.repository.LearningRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LearningStatisticsState(
    val isLoading: Boolean = true,
    val statistics: LearningStatistics? = null,
    val error: LearningError? = null,
)

sealed interface LearningStatisticsAction {
    data object RetryLoad : LearningStatisticsAction
}

class LearningStatisticsViewModel(
    private val repository: LearningRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(LearningStatisticsState())
    val state = _state.asStateFlow()

    init {
        loadStatistics()
    }

    fun onAction(action: LearningStatisticsAction) {
        when (action) {
            LearningStatisticsAction.RetryLoad -> loadStatistics()
        }
    }

    private fun loadStatistics() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getStatistics()) {
                is Result.Success -> _state.update {
                    it.copy(isLoading = false, statistics = result.data, error = null)
                }
                is Result.Failure -> _state.update {
                    it.copy(isLoading = false, error = result.error)
                }
            }
        }
    }
}
