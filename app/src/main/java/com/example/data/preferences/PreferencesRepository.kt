package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "dandoon_prefs")

enum class AgeTier(val labelFa: String, val shortLabelFa: String) {
    YOUNG_3_TO_5("۳ تا ۵ سال (ساده)", "۳ تا ۵ سال"),
    OLDER_6_TO_9("۶ تا ۹ سال (چالشی)", "۶ تا ۹ سال")
}

data class AppPreferences(
    val isSoundEnabled: Boolean = true,
    val isVoiceGuideEnabled: Boolean = true,
    val ageTier: AgeTier = AgeTier.OLDER_6_TO_9,
    val childNickname: String = "قهرمان کوچولو"
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VOICE_GUIDE_ENABLED = booleanPreferencesKey("voice_guide_enabled")
        val IS_YOUNG_AGE = booleanPreferencesKey("is_young_age")
        val CHILD_NICKNAME = stringPreferencesKey("child_nickname")
    }

    val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        val isYoung = prefs[Keys.IS_YOUNG_AGE] ?: false
        AppPreferences(
            isSoundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            isVoiceGuideEnabled = prefs[Keys.VOICE_GUIDE_ENABLED] ?: true,
            ageTier = if (isYoung) AgeTier.YOUNG_3_TO_5 else AgeTier.OLDER_6_TO_9,
            childNickname = prefs[Keys.CHILD_NICKNAME] ?: "قهرمان کوچولو"
        )
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setVoiceGuideEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VOICE_GUIDE_ENABLED] = enabled }
    }

    suspend fun setAgeTier(tier: AgeTier) {
        context.dataStore.edit { it[Keys.IS_YOUNG_AGE] = (tier == AgeTier.YOUNG_3_TO_5) }
    }

    suspend fun setChildNickname(name: String) {
        val trimmed = name.trim().ifEmpty { "قهرمان کوچولو" }
        context.dataStore.edit { it[Keys.CHILD_NICKNAME] = trimmed }
    }
}
