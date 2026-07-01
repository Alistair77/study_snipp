package com.aininja.app.ui.screens.home

import androidx.lifecycle.ViewModel
import com.aininja.app.data.model.Question
import com.aininja.app.data.model.Session
import com.aininja.app.data.model.Snippet
import com.aininja.app.data.repository.CourseRepository
import com.aininja.app.data.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class HomeUiState(
    val session: Session = CourseRepository.getTodaySession(),
    val recentSnippets: List<Snippet> = emptyList(),
    val selectedRole: String = "AI/ML Engineer",
)

class HomeViewModel : ViewModel() {
    private val _state = MutableStateFlow(HomeUiState())
    val state = _state.asStateFlow()

    init {
        loadData()
    }

    fun updateRole(role: String) {
        _state.value = _state.value.copy(selectedRole = role)
    }

    private fun loadData() {
        ProgressRepository.checkStreak()
        val session = CourseRepository.getTodaySession()
        _state.value = HomeUiState(
            session = session,
            recentSnippets = session.todaySnippets,
        )
    }
}
