package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SiuuuAudioEngine
import com.example.audio.SiuuuSoundMode
import com.example.model.SiuuuUiState
import com.example.network.Cr7NetworkRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SiuuuViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("siuuu_prefs", Context.MODE_PRIVATE)
    private val audioEngine = SiuuuAudioEngine(application)
    private val networkRepository = Cr7NetworkRepository()

    private val _uiState = MutableStateFlow(SiuuuUiState())
    val uiState: StateFlow<SiuuuUiState> = _uiState.asStateFlow()

    private var comboResetJob: Job? = null
    private var lastTapTime: Long = 0L

    init {
        val savedCount = prefs.getInt("total_count", 0)
        val savedHighestCombo = prefs.getInt("highest_combo", 0)
        val savedModeName = prefs.getString("sound_mode", SiuuuSoundMode.CLASSIC.name)
        val savedMode = try { SiuuuSoundMode.valueOf(savedModeName ?: SiuuuSoundMode.CLASSIC.name) } catch (_: Exception) { SiuuuSoundMode.CLASSIC }

        _uiState.update {
            it.copy(
                totalCount = savedCount,
                highestCombo = savedHighestCombo,
                soundMode = savedMode
            )
        }

        refreshStatsFromNetwork()
    }

    fun refreshStatsFromNetwork() {
        viewModelScope.launch {
            _uiState.update { it.copy(isStatsLoading = true) }
            val stats = networkRepository.fetchLatestStats()
            _uiState.update {
                it.copy(
                    goals = "${stats.goals}",
                    assists = "${stats.assists}",
                    trophies = "${stats.trophies}",
                    statsNetworkSource = stats.source,
                    isStatsLoading = false
                )
            }
        }
    }

    fun onSiuuuPressed() {
        val currentTime = System.currentTimeMillis()
        val isComboActive = (currentTime - lastTapTime) < 2800L // Tapped within 2.8 seconds
        lastTapTime = currentTime

        val newCount = _uiState.value.totalCount + 1
        val newCombo = if (isComboActive) _uiState.value.currentCombo + 1 else 1
        val newHighestCombo = maxOf(_uiState.value.highestCombo, newCombo)

        // Save total count & combo
        prefs.edit()
            .putInt("total_count", newCount)
            .putInt("highest_combo", newHighestCombo)
            .apply()

        _uiState.update { state ->
            state.copy(
                totalCount = newCount,
                currentCombo = newCombo,
                highestCombo = newHighestCombo,
                isCelebrating = true,
                triggerId = currentTime
            )
        }

        // Play audio
        if (_uiState.value.soundEnabled) {
            audioEngine.playSiuuu(
                mode = _uiState.value.soundMode,
                pitchOffset = _uiState.value.pitchMultiplier,
                enableVibration = _uiState.value.vibrationEnabled
            )
        }

        // Reset celebration visual state after animation window
        viewModelScope.launch {
            delay(1600L)
            _uiState.update { it.copy(isCelebrating = false) }
        }

        // Reset combo counter if inactive for 3 seconds
        comboResetJob?.cancel()
        comboResetJob = viewModelScope.launch {
            delay(3000L)
            _uiState.update { it.copy(currentCombo = 0) }
        }
    }

    fun setSoundMode(mode: SiuuuSoundMode) {
        prefs.edit().putString("sound_mode", mode.name).apply()
        _uiState.update { it.copy(soundMode = mode) }
    }

    fun setPitchMultiplier(pitch: Float) {
        _uiState.update { it.copy(pitchMultiplier = pitch) }
    }

    fun toggleVibration(enabled: Boolean) {
        _uiState.update { it.copy(vibrationEnabled = enabled) }
    }

    fun toggleFlash(enabled: Boolean) {
        _uiState.update { it.copy(flashEnabled = enabled) }
    }

    fun toggleSound(enabled: Boolean) {
        _uiState.update { it.copy(soundEnabled = enabled) }
    }

    fun resetStats() {
        prefs.edit().clear().apply()
        _uiState.update {
            it.copy(
                totalCount = 0,
                currentCombo = 0,
                highestCombo = 0
            )
        }
    }
}
