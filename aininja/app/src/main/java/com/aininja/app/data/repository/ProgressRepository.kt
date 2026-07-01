package com.aininja.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.aininja.app.data.model.UserProgress
import com.aininja.app.data.model.achievements
import com.aininja.app.data.model.xpToLevel
import com.aininja.app.data.network.ApiService
import com.aininja.app.data.network.ProgressPayload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ProgressRepository {

    private const val PREFS_NAME = "aininja_progress"
    private const val KEY_XP = "xp"
    private const val KEY_QUIZZES = "quizzes_completed"
    private const val KEY_CORRECT = "correct_answers"
    private const val KEY_STREAK = "streak_days"
    private const val KEY_LAST_DATE = "last_active_date"
    private const val KEY_SNIPPETS = "snippets_viewed"
    private const val KEY_CODELABS = "codelabs_completed"
    private const val KEY_ACHIEVEMENTS = "unlocked_achievements"
    private const val KEY_LAST_SYNC = "last_sync_time"

    private var prefs: SharedPreferences? = null
    private var authToken: String? = null
    private var userId: String? = null

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun setAuth(token: String, uid: String) {
        authToken = token
        userId = uid
    }

    fun clearAuth() {
        authToken = null
        userId = null
    }

    fun getProgress(): UserProgress {
        val prefs = prefs ?: return UserProgress()
        val achievementsStr = prefs.getString(KEY_ACHIEVEMENTS, "") ?: ""
        return UserProgress(
            xp = prefs.getInt(KEY_XP, 0),
            quizzesCompleted = prefs.getInt(KEY_QUIZZES, 0),
            correctAnswers = prefs.getInt(KEY_CORRECT, 0),
            streakDays = prefs.getInt(KEY_STREAK, 0),
            lastActiveDate = prefs.getString(KEY_LAST_DATE, "") ?: "",
            snippetsViewed = prefs.getInt(KEY_SNIPPETS, 0),
            codeLabsCompleted = prefs.getInt(KEY_CODELABS, 0),
            unlockedAchievements = if (achievementsStr.isNotEmpty())
                achievementsStr.split(",").filter { it.isNotEmpty() }.toSet()
            else emptySet()
        )
    }

    fun addXp(amount: Int): Int {
        val current = getProgress()
        val newXp = current.xp + amount
        prefs?.edit()?.putInt(KEY_XP, newXp)?.apply()
        return newXp
    }

    fun incrementQuizzes(): Int {
        val current = getProgress()
        val newCount = current.quizzesCompleted + 1
        prefs?.edit()?.putInt(KEY_QUIZZES, newCount)?.apply()
        return newCount
    }

    fun addCorrectAnswers(count: Int) {
        val current = getProgress()
        val newCorrect = current.correctAnswers + count
        prefs?.edit()?.putInt(KEY_CORRECT, newCorrect)?.apply()
    }

    fun checkStreak(): Int {
        val current = getProgress()
        val today = todayDate()
        if (current.lastActiveDate == today) return current.streakDays

        val yesterday = yesterdayDate()
        val newStreak = if (current.lastActiveDate == yesterday) {
            current.streakDays + 1
        } else {
            1
        }
        prefs?.edit()
            ?.putInt(KEY_STREAK, newStreak)
            ?.putString(KEY_LAST_DATE, today)
            ?.apply()
        return newStreak
    }

    fun incrementSnippets() {
        val current = getProgress()
        prefs?.edit()?.putInt(KEY_SNIPPETS, current.snippetsViewed + 1)?.apply()
    }

    fun incrementCodeLabs() {
        val current = getProgress()
        prefs?.edit()?.putInt(KEY_CODELABS, current.codeLabsCompleted + 1)?.apply()
    }

    fun unlockAchievement(id: String): Boolean {
        val current = getProgress()
        if (id in current.unlockedAchievements) return false
        val updated = current.unlockedAchievements + id
        prefs?.edit()?.putString(KEY_ACHIEVEMENTS, updated.joinToString(","))?.apply()
        return true
    }

    fun checkNewAchievements(progress: UserProgress): List<com.aininja.app.data.model.Achievement> {
        val newlyUnlocked = mutableListOf<com.aininja.app.data.model.Achievement>()
        achievements.forEach { achievement ->
            if (achievement.id !in progress.unlockedAchievements &&
                achievement.condition(progress)
            ) {
                if (unlockAchievement(achievement.id)) {
                    addXp(achievement.xpReward)
                    newlyUnlocked.add(achievement)
                }
            }
        }
        return newlyUnlocked
    }

    suspend fun syncToBackend(): Boolean {
        val token = authToken ?: return false
        val progress = getProgress()
        val payload = ProgressPayload(
            xp = progress.xp,
            level = xpToLevel(progress.xp),
            quizzes_completed = progress.quizzesCompleted,
            correct_answers = progress.correctAnswers,
            streak_days = progress.streakDays,
            snippets_viewed = progress.snippetsViewed,
            codelabs_completed = progress.codeLabsCompleted,
            unlocked_achievements = progress.unlockedAchievements.toList()
        )
        return withContext(Dispatchers.IO) {
            try {
                val result = ApiService.syncProgress(
                    userId = userId ?: "",
                    token = token,
                    payload = payload
                )
                if (result.isSuccess) {
                    prefs?.edit()?.putLong(KEY_LAST_SYNC, System.currentTimeMillis())?.apply()
                    true
                } else false
            } catch (e: Exception) {
                false
            }
        }
    }

    fun getLastSyncTime(): Long {
        return prefs?.getLong(KEY_LAST_SYNC, 0L) ?: 0L
    }

    fun reset() {
        prefs?.edit()?.clear()?.apply()
    }

    private fun todayDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun yesterdayDate(): String {
        val cal = java.util.Calendar.getInstance()
        cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(cal.time)
    }
}
