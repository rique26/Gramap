package com.rique.gramap.features.learning.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rique.gramap.core.domain.Result
import com.rique.gramap.features.learning.domain.model.LearningError
import com.rique.gramap.features.learning.domain.repository.SpacedReviewRepository
import com.rique.gramap.features.learning.presentation.model.ReviewCategory
import com.rique.gramap.features.learning.presentation.model.reviewCategoryFor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class ReviewTopicUi(val id: String, val name: String, val category: ReviewCategory)

internal data class ReviewTopicsState(
    val isLoading: Boolean = true,
    val query: String = "",
    val topics: List<ReviewTopicUi> = emptyList(),
    val error: LearningError? = null,
    val expandedCategory: ReviewCategory? = null,
) {
    val isSearching: Boolean get() = query.isNotBlank()

    val matchingTopics: List<ReviewTopicUi>
        get() {
            val term = query.trim().searchKey()
            return topics.filter { it.name.searchKey().contains(term) }
        }
}

internal sealed interface ReviewTopicsAction {
    data class QueryChanged(val query: String) : ReviewTopicsAction
    data class ToggleCategory(val category: ReviewCategory) : ReviewTopicsAction
    data object RetryLoad : ReviewTopicsAction
}

internal class ReviewTopicsViewModel(
    private val repository: SpacedReviewRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val _state = MutableStateFlow(
        ReviewTopicsState(
            query = savedStateHandle[QUERY] ?: "",
            expandedCategory = ReviewCategory.entries.firstOrNull { it.name == savedStateHandle.get<String>(CATEGORY) },
        ),
    )
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun onAction(action: ReviewTopicsAction) {
        when (action) {
            is ReviewTopicsAction.QueryChanged -> {
                savedStateHandle[QUERY] = action.query
                _state.update { it.copy(query = action.query) }
            }
            is ReviewTopicsAction.ToggleCategory -> {
                val expandedCategory = action.category.takeUnless { it == _state.value.expandedCategory }
                savedStateHandle[CATEGORY] = expandedCategory?.name
                _state.update { it.copy(expandedCategory = expandedCategory) }
            }
            ReviewTopicsAction.RetryLoad -> load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getReviewTopics()) {
                is Result.Success -> {
                    val topics = result.data.sortedBy { it.name.searchKey() }
                        .map { ReviewTopicUi(it.id, it.name, reviewCategoryFor(it.id)) }
                    _state.update { it.copy(isLoading = false, topics = topics) }
                }
                is Result.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }

    private companion object {
        const val QUERY = "reviewTopicQuery"
        const val CATEGORY = "reviewExpandedCategory"
    }
}

private fun String.searchKey(): String = buildString {
    for (character in this@searchKey.lowercase()) {
        when (character) {
            in '\u0300'..'\u036f' -> Unit
            'á', 'à', 'â', 'ã', 'ä' -> append('a')
            'é', 'è', 'ê', 'ë' -> append('e')
            'í', 'ì', 'î', 'ï' -> append('i')
            'ó', 'ò', 'ô', 'õ', 'ö' -> append('o')
            'ú', 'ù', 'û', 'ü' -> append('u')
            'ç' -> append('c')
            else -> append(character)
        }
    }
}
