package com.aininja.app.ui.screens.quiz

import androidx.lifecycle.ViewModel
import com.aininja.app.data.model.Question
import com.aininja.app.data.model.Snippet
import com.aininja.app.data.repository.CourseRepository
import com.aininja.app.data.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class QuizUiState(
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswer: Int? = null,
    val showResult: Boolean = false,
    val score: Int = 0,
    val isFinished: Boolean = false,
    val currentSnippet: Snippet? = null,
    val xpEarned: Int = 0
)

class QuizViewModel : ViewModel() {
    private val _state = MutableStateFlow(QuizUiState())
    val state = _state.asStateFlow()

    fun startQuiz(moduleId: String? = null) {
        val questions = if (moduleId != null) {
            val course = CourseRepository.getCourses().first()
            course.modules.find { it.id == moduleId }?.questions ?: CourseRepository.getAllQuestions()
        } else {
            CourseRepository.getTodaySession().let { session ->
                listOf(session.todayQuestion) + CourseRepository.getAllQuestions().take(4)
            }
        }
        _state.value = QuizUiState(
            questions = questions,
            currentIndex = 0
        )
    }

    fun selectAnswer(index: Int) {
        val currentState = _state.value
        if (currentState.showResult || currentState.isFinished) return

        val question = currentState.questions[currentState.currentIndex]
        val isCorrect = index == question.correctIndex

        _state.value = currentState.copy(
            selectedAnswer = index,
            showResult = true,
            score = if (isCorrect) currentState.score + 1 else currentState.score,
            currentSnippet = question.snippet
        )
    }

    fun nextQuestion() {
        val currentState = _state.value
        val nextIndex = currentState.currentIndex + 1

        if (nextIndex >= currentState.questions.size) {
            val correctCount = currentState.score
            val xpFromCorrect = correctCount * 10
            val xpFromCompletion = 50
            val totalXp = xpFromCorrect + xpFromCompletion

            ProgressRepository.addXp(totalXp)
            ProgressRepository.addCorrectAnswers(correctCount)
            ProgressRepository.incrementQuizzes()
            ProgressRepository.checkStreak()

            _state.value = currentState.copy(
                isFinished = true,
                showResult = false,
                selectedAnswer = null,
                xpEarned = totalXp
            )
        } else {
            _state.value = currentState.copy(
                currentIndex = nextIndex,
                selectedAnswer = null,
                showResult = false,
                currentSnippet = null
            )
        }
    }

    fun restart() {
        _state.value = QuizUiState()
        startQuiz()
    }
}
