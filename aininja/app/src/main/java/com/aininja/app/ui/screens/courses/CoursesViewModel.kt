package com.aininja.app.ui.screens.courses

import androidx.lifecycle.ViewModel
import com.aininja.app.data.model.Course
import com.aininja.app.data.repository.CourseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CoursesUiState(
    val courses: List<Course> = emptyList(),
)

class CoursesViewModel : ViewModel() {
    private val _state = MutableStateFlow(CoursesUiState())
    val state = _state.asStateFlow()

    init {
        _state.value = CoursesUiState(
            courses = CourseRepository.getCourses()
        )
    }
}
