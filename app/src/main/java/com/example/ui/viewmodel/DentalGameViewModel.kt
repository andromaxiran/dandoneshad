package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.audio.AudioFeedbackEngine
import com.example.audio.SoundEffectType
import com.example.data.local.DailyBrushLogEntity
import com.example.data.local.StageProgressEntity
import com.example.data.local.StickerEntity
import com.example.data.preferences.AgeTier
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.PreferencesRepository
import com.example.data.repository.DentalProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class VictorySummary(
    val stageId: Int?,
    val isDailyMorning: Boolean? = null,
    val stars: Int,
    val score: Int,
    val newlyUnlockedStickers: List<StickerEntity>
)

data class MainUiState(
    val isReady: Boolean = false,
    val stages: List<StageProgressEntity> = emptyList(),
    val stickers: List<StickerEntity> = emptyList(),
    val dailyLogs: List<DailyBrushLogEntity> = emptyList(),
    val todayLog: DailyBrushLogEntity? = null,
    val preferences: AppPreferences = AppPreferences(),
    val victorySummary: VictorySummary? = null
) {
    val totalStars: Int get() = stages.sumOf { it.starsEarned }
    val unlockedStickersCount: Int get() = stickers.count { it.isUnlocked }
    val dailyStreakDays: Int get() = dailyLogs.count { it.morningDone || it.nightDone }
}

class DentalGameViewModel(
    private val progressRepo: DentalProgressRepository,
    private val prefsRepo: PreferencesRepository,
    private val audioEngine: AudioFeedbackEngine
) : ViewModel() {

    private val victoryFlow = MutableStateFlow<VictorySummary?>(null)

    val uiState: StateFlow<MainUiState> = combine(
        progressRepo.stagesFlow,
        progressRepo.stickersFlow,
        progressRepo.dailyLogsFlow,
        prefsRepo.preferencesFlow,
        victoryFlow
    ) { stages, stickers, logs, prefs, victory ->
        audioEngine.updatePreferences(prefs.isSoundEnabled, prefs.isVoiceGuideEnabled)
        val todayKey = progressRepo.todayKey()
        MainUiState(
            isReady = stages.isNotEmpty(),
            stages = stages,
            stickers = stickers,
            dailyLogs = logs,
            todayLog = logs.firstOrNull { it.dateKey == todayKey },
            preferences = prefs,
            victorySummary = victory
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    init {
        viewModelScope.launch {
            progressRepo.ensureSeeded()
        }
    }

    fun toggleSound() {
        val next = !uiState.value.preferences.isSoundEnabled
        viewModelScope.launch {
            prefsRepo.setSoundEnabled(next)
            if (next) audioEngine.playEffect(SoundEffectType.TAP_POP)
        }
    }

    fun toggleVoiceGuide() {
        val next = !uiState.value.preferences.isVoiceGuideEnabled
        viewModelScope.launch {
            prefsRepo.setVoiceGuideEnabled(next)
            if (next) {
                audioEngine.speakPersian("راهنمای صوتی روشن شد!")
            }
        }
    }

    fun setAgeTier(tier: AgeTier) {
        viewModelScope.launch {
            prefsRepo.setAgeTier(tier)
            audioEngine.playEffect(SoundEffectType.TAP_POP)
        }
    }

    fun playEffect(effect: SoundEffectType) {
        audioEngine.playEffect(effect)
    }

    fun speakPersian(text: String) {
        audioEngine.speakPersian(text)
    }

    fun stopSpeech() {
        audioEngine.stopSpeech()
    }

    fun completeStage(stageId: Int, stars: Int, score: Int) {
        viewModelScope.launch {
            val unlocked = progressRepo.recordStageCompletion(stageId, stars, score)
            audioEngine.playEffect(SoundEffectType.VICTORY_FANFARE)
            audioEngine.speakPersian("آفرین قهرمان! مرحله با موفقیت تموم شد!")
            victoryFlow.value = VictorySummary(
                stageId = stageId,
                stars = stars,
                score = score,
                newlyUnlockedStickers = unlocked
            )
        }
    }

    fun completeDailyBrush(isMorning: Boolean) {
        viewModelScope.launch {
            val unlocked = progressRepo.recordDailyBrush(isMorning)
            audioEngine.playEffect(SoundEffectType.VICTORY_FANFARE)
            val msg = if (isMorning) {
                "آفرین! مسواک صبح ثبت شد و دندون‌هات درخشان شدن!"
            } else {
                "عالی بود! مسواک شب ثبت شد و می‌تونی با خیال راحت بخوابی!"
            }
            audioEngine.speakPersian(msg)
            victoryFlow.value = VictorySummary(
                stageId = null,
                isDailyMorning = isMorning,
                stars = 3,
                score = 150,
                newlyUnlockedStickers = unlocked
            )
        }
    }

    fun clearVictory() {
        victoryFlow.value = null
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DentalGameViewModel(
                        progressRepo = container.progressRepository,
                        prefsRepo = container.preferencesRepository,
                        audioEngine = container.audioEngine
                    ) as T
                }
            }
    }
}
