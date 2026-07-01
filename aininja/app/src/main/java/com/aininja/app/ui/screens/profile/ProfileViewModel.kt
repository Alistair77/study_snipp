package com.aininja.app.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aininja.app.data.model.Achievement
import com.aininja.app.data.model.UserProgress
import com.aininja.app.data.model.achievements
import com.aininja.app.data.model.xpForNextLevel
import com.aininja.app.data.model.xpInCurrentLevel
import com.aininja.app.data.model.xpToLevel
import com.aininja.app.data.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileState(
    val progress: UserProgress = UserProgress(),
    val achievements: List<Achievement> = com.aininja.app.data.model.achievements,
    val level: Int = 1,
    val xpInLevel: Int = 0,
    val xpToNext: Int = 250,
    val recentlyUnlocked: Achievement? = null,
    val isSyncing: Boolean = false,
    val syncStatus: String? = null
)

class ProfileViewModel : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    fun loadProgress() {
        val progress = ProgressRepository.getProgress()
        val newlyUnlocked = ProgressRepository.checkNewAchievements(progress)
        val updated = ProgressRepository.getProgress()
        _state.value = _state.value.copy(
            progress = updated,
            level = xpToLevel(updated.xp),
            xpInLevel = xpInCurrentLevel(updated.xp),
            xpToNext = xpForNextLevel(updated.xp),
            recentlyUnlocked = newlyUnlocked.firstOrNull()
        )
    }

    fun dismissUnlock() {
        _state.value = _state.value.copy(recentlyUnlocked = null)
    }

    fun syncWithBackend() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isSyncing = true, syncStatus = null)
            try {
                val progress = ProgressRepository.getProgress()
                val result = ProgressRepository.syncToBackend()
                _state.value = _state.value.copy(
                    isSyncing = false,
                    syncStatus = if (result) "Synced successfully" else "Sync failed"
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isSyncing = false,
                    syncStatus = "Sync failed: ${e.message}"
                )
            }
        }
    }
}
