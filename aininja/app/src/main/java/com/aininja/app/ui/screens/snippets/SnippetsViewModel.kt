package com.aininja.app.ui.screens.snippets

import androidx.lifecycle.ViewModel
import com.aininja.app.data.model.Snippet
import com.aininja.app.data.repository.CourseRepository
import com.aininja.app.data.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SnippetsUiState(
    val snippets: List<Snippet> = emptyList(),
    val categories: List<String> = emptyList(),
    val selectedCategory: String? = null,
)

class SnippetsViewModel : ViewModel() {
    private val _state = MutableStateFlow(SnippetsUiState())
    val state = _state.asStateFlow()

    init {
        ProgressRepository.incrementSnippets()
        _state.value = SnippetsUiState(
            snippets = CourseRepository.getAllSnippets(),
            categories = CourseRepository.getCategories()
        )
    }

    fun filterByCategory(category: String?) {
        _state.value = _state.value.copy(
            selectedCategory = if (_state.value.selectedCategory == category) null else category,
            snippets = if (_state.value.selectedCategory == category) {
                CourseRepository.getAllSnippets()
            } else {
                CourseRepository.getSnippetsByCategory(category ?: "")
            }
        )
    }
}
