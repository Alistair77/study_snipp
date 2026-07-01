package com.aininja.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.widget.RemoteViews
import com.aininja.app.MainActivity
import com.aininja.app.R
import com.aininja.app.data.model.Question
import com.aininja.app.data.model.Snippet
import com.aininja.app.data.repository.CourseRepository
import kotlin.random.Random

class QuizWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_ANSWER -> handleAnswer(context, intent)
            ACTION_NEXT -> handleNext(context, intent)
            ACTION_SWIPE -> handleSwipe(context, intent)
        }
    }

    private fun handleAnswer(context: Context, intent: Intent) {
        val appWidgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )
        val selectedIndex = intent.getIntExtra(EXTRA_SELECTED_INDEX, -1)
        val questionIndex = intent.getIntExtra(EXTRA_QUESTION_INDEX, 0)
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID || selectedIndex < 0) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putInt("${KEY_SELECTED}_$appWidgetId", selectedIndex)
            .putInt("${KEY_QUESTION}_$appWidgetId", questionIndex)
            .apply()
        refreshWidget(context, appWidgetId)
    }

    private fun handleNext(context: Context, intent: Intent) {
        val appWidgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val currentIndex = prefs.getInt("${KEY_QUESTION}_$appWidgetId", 0)
        val nextIndex = (currentIndex + 1) % questions.size
        prefs.edit()
            .putInt("${KEY_QUESTION}_$appWidgetId", nextIndex)
            .remove("${KEY_SELECTED}_$appWidgetId")
            .apply()
        refreshWidget(context, appWidgetId)
    }

    private fun handleSwipe(context: Context, intent: Intent) {
        val appWidgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val currentMode = prefs.getInt("${KEY_MODE}_$appWidgetId", 0)
        val nextMode = (currentMode + 1) % 4
        prefs.edit()
            .putInt("${KEY_MODE}_$appWidgetId", nextMode)
            .remove("${KEY_SELECTED}_$appWidgetId")
            .apply()
        refreshWidget(context, appWidgetId)
    }

    private fun refreshWidget(context: Context, appWidgetId: Int) {
        val manager = AppWidgetManager.getInstance(context)
        updateAppWidget(context, manager, appWidgetId)
    }

    companion object {
        const val ACTION_ANSWER = "com.aininja.app.ACTION_ANSWER"
        const val ACTION_NEXT = "com.aininja.app.ACTION_NEXT"
        const val ACTION_SWIPE = "com.aininja.app.ACTION_SWIPE"
        const val EXTRA_SELECTED_INDEX = "selected_index"
        const val EXTRA_QUESTION_INDEX = "question_index"
        const val PREFS_NAME = "com.aininja.app.widget"
        const val KEY_SELECTED = "selected"
        const val KEY_QUESTION = "question"
        const val KEY_MODE = "mode"

        private val questions: List<Question> by lazy { CourseRepository.getAllQuestions() }
        private val snippets: List<Snippet> by lazy { CourseRepository.getAllSnippets() }

        private val quotes = listOf(
            "\"The best way to learn is to build.\"",
            "\"Code is like humor. When you have to explain it, it's bad.\"",
            "\"First, solve the problem. Then, write the code.\"",
            "\"Talk is cheap. Show me the code.\"",
            "\"Any fool can write code that a computer can understand.\"",
            "\"Simplicity is the soul of efficiency.\"",
            "\"Make it work, make it right, make it fast.\"",
            "\"Learning AI is a journey, not a destination.\"",
        )

        private fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val mode = prefs.getInt("${KEY_MODE}_$appWidgetId", 0)
            val views = RemoteViews(context.packageName, R.layout.widget_quiz)

            when (mode) {
                0 -> showQuizMode(context, views, prefs, appWidgetId)
                1 -> showSnippetMode(context, views, prefs, appWidgetId)
                2 -> showSessionMode(context, views, appWidgetId)
                3 -> showQuoteMode(context, views, appWidgetId)
            }

            // Swipe button
            val swipeIntent = Intent(context, QuizWidget::class.java).apply {
                action = ACTION_SWIPE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            val swipePendingIntent = PendingIntent.getBroadcast(
                context, appWidgetId * 100, swipeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_title, swipePendingIntent)

            // Open app on container
            val openIntent = Intent(context, MainActivity::class.java)
            val openPendingIntent = PendingIntent.getActivity(
                context, appWidgetId, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_container, openPendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun showQuizMode(
            context: Context,
            views: RemoteViews,
            prefs: SharedPreferences,
            appWidgetId: Int
        ) {
            val questionIndex = prefs.getInt("${KEY_QUESTION}_$appWidgetId", 0)
            val selectedAnswer = prefs.getInt("${KEY_SELECTED}_$appWidgetId", -1)
            val question = questions[questionIndex % questions.size]
            val hasAnswered = selectedAnswer >= 0
            val isCorrect = hasAnswered && selectedAnswer == question.correctIndex

            views.setTextViewText(R.id.widget_title, "📝 Quiz")
            views.setTextViewText(R.id.widget_question, question.text)

            if (hasAnswered) {
                views.setViewVisibility(R.id.widget_options_container, android.view.View.GONE)
                val resultText = if (isCorrect) "✅ Correct!"
                else "❌ Answer: ${question.options[question.correctIndex]}"
                views.setTextViewText(R.id.widget_result, resultText)
                views.setViewVisibility(R.id.widget_result, android.view.View.VISIBLE)
                question.snippet?.let { snippet ->
                    views.setTextViewText(R.id.widget_snippet, "💡 ${snippet.tip}")
                    views.setViewVisibility(R.id.widget_snippet, android.view.View.VISIBLE)
                }
                val nextIntent = Intent(context, QuizWidget::class.java).apply {
                    action = ACTION_NEXT
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                }
                val nextPendingIntent = PendingIntent.getBroadcast(
                    context, appWidgetId, nextIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_result, nextPendingIntent)
                views.setOnClickPendingIntent(R.id.widget_snippet, nextPendingIntent)
            } else {
                views.setViewVisibility(R.id.widget_options_container, android.view.View.VISIBLE)
                views.setViewVisibility(R.id.widget_result, android.view.View.GONE)
                views.setViewVisibility(R.id.widget_snippet, android.view.View.GONE)
                question.options.forEachIndexed { index, option ->
                    val optionId = when (index) {
                        0 -> R.id.option_0; 1 -> R.id.option_1
                        2 -> R.id.option_2; 3 -> R.id.option_3
                        else -> return@forEachIndexed
                    }
                    views.setTextViewText(optionId, option)
                    val answerIntent = Intent(context, QuizWidget::class.java).apply {
                        action = ACTION_ANSWER
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                        putExtra(EXTRA_SELECTED_INDEX, index)
                        putExtra(EXTRA_QUESTION_INDEX, questionIndex)
                    }
                    val pendingIntent = PendingIntent.getBroadcast(
                        context, appWidgetId * 10 + index, answerIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    views.setOnClickPendingIntent(optionId, pendingIntent)
                }
            }
            views.setTextViewText(R.id.widget_mode_hint, "Tap title to flip · Next →")
        }

        private fun showSnippetMode(
            context: Context,
            views: RemoteViews,
            prefs: SharedPreferences,
            appWidgetId: Int
        ) {
            val index = prefs.getInt("${KEY_QUESTION}_$appWidgetId", 0) % snippets.size
            val snippet = snippets[index]
            views.setTextViewText(R.id.widget_title, "💻 ${snippet.category}")
            views.setTextViewText(R.id.widget_question, snippet.title)
            views.setTextViewText(R.id.widget_result, snippet.tip)
            views.setTextViewText(R.id.widget_snippet, snippet.code.take(200))
            views.setViewVisibility(R.id.widget_options_container, android.view.View.GONE)
            views.setViewVisibility(R.id.widget_result, android.view.View.VISIBLE)
            views.setViewVisibility(R.id.widget_snippet, android.view.View.VISIBLE)
            views.setTextViewText(R.id.widget_mode_hint, "Tap title to flip · Next →")

            val nextIntent = Intent(context, QuizWidget::class.java).apply {
                action = ACTION_NEXT
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            val nextPendingIntent = PendingIntent.getBroadcast(
                context, appWidgetId, nextIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_result, nextPendingIntent)
        }

        private fun showSessionMode(
            context: Context,
            views: RemoteViews,
            appWidgetId: Int
        ) {
            val session = CourseRepository.getTodaySession()
            views.setTextViewText(R.id.widget_title, "📅 Today's Session")
            views.setTextViewText(R.id.widget_question, session.title)
            views.setTextViewText(R.id.widget_result, session.subtitle)
            views.setTextViewText(R.id.widget_snippet, "5 questions today · Keep learning!")
            views.setViewVisibility(R.id.widget_options_container, android.view.View.GONE)
            views.setViewVisibility(R.id.widget_result, android.view.View.VISIBLE)
            views.setViewVisibility(R.id.widget_snippet, android.view.View.VISIBLE)
            views.setTextViewText(R.id.widget_mode_hint, "Tap title to flip · Swipe to explore")
        }

        private fun showQuoteMode(
            context: Context,
            views: RemoteViews,
            appWidgetId: Int
        ) {
            val quoteIndex = appWidgetId % quotes.size
            views.setTextViewText(R.id.widget_title, "✨ Daily Motivation")
            views.setTextViewText(R.id.widget_question, quotes[quoteIndex])
            views.setTextViewText(R.id.widget_result, "Keep coding, keep learning!")
            views.setTextViewText(R.id.widget_snippet, "AINinja · Your AI learning companion")
            views.setViewVisibility(R.id.widget_options_container, android.view.View.GONE)
            views.setViewVisibility(R.id.widget_result, android.view.View.VISIBLE)
            views.setViewVisibility(R.id.widget_snippet, android.view.View.VISIBLE)
            views.setTextViewText(R.id.widget_mode_hint, "Tap title to flip · More →")
        }
    }
}
