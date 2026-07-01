package com.aininja.app.data.model

data class Course(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val color: Long,
    val modules: List<Module>
)

data class Module(
    val id: String,
    val title: String,
    val description: String,
    val questions: List<Question>,
    val snippets: List<Snippet>
)

data class Question(
    val id: String,
    val text: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val snippet: Snippet?
)

data class Snippet(
    val id: String,
    val title: String,
    val code: String,
    val tip: String,
    val category: String
)

data class Session(
    val title: String,
    val subtitle: String,
    val todayQuestion: Question,
    val todaySnippets: List<Snippet>,
    val courseId: String
)

sealed class QuizState {
    data object Idle : QuizState()
    data class ShowingQuestion(val question: Question, val index: Int, val total: Int) : QuizState()
    data class Answered(
        val question: Question,
        val selectedIndex: Int,
        val isCorrect: Boolean,
        val index: Int,
        val total: Int
    ) : QuizState()
    data object Finished : QuizState()
}
