package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.aureoleDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "aureole_preferences",
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val HAS_ACCEPTED_SAFETY = booleanPreferencesKey("has_accepted_safety")
        val DRONE_VOLUME = floatPreferencesKey("drone_volume")
        val BINAURAL_VOLUME = floatPreferencesKey("binaural_volume")
        val MAX_TORCH_INTENSITY = floatPreferencesKey("max_torch_intensity")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val COMPLETED_SESSIONS_COUNT = intPreferencesKey("completed_sessions_count")
        val TOTAL_MINUTES_COMPLETED = intPreferencesKey("total_minutes_completed")
        val LAST_COMPLETED_PROGRAM_ID = stringPreferencesKey("last_completed_program_id")
    }

    val userPreferences: Flow<UserPreferences> = context.aureoleDataStore.data.map { prefs ->
        UserPreferences(
            hasAcceptedSafety = prefs[Keys.HAS_ACCEPTED_SAFETY] ?: false,
            droneVolume = (prefs[Keys.DRONE_VOLUME] ?: 0.65f).coerceIn(0f, 1f),
            binauralVolume = (prefs[Keys.BINAURAL_VOLUME] ?: 0.45f).coerceIn(0f, 1f),
            maxTorchIntensity = (prefs[Keys.MAX_TORCH_INTENSITY] ?: 0.85f).coerceIn(0.2f, 1f),
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            completedSessionsCount = prefs[Keys.COMPLETED_SESSIONS_COUNT] ?: 0,
            totalMinutesCompleted = prefs[Keys.TOTAL_MINUTES_COMPLETED] ?: 0,
            lastCompletedProgramId = prefs[Keys.LAST_COMPLETED_PROGRAM_ID],
        )
    }

    suspend fun setSafetyAccepted(accepted: Boolean) {
        context.aureoleDataStore.edit { it[Keys.HAS_ACCEPTED_SAFETY] = accepted }
    }

    suspend fun setDroneVolume(volume: Float) {
        context.aureoleDataStore.edit { it[Keys.DRONE_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setBinauralVolume(volume: Float) {
        context.aureoleDataStore.edit { it[Keys.BINAURAL_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setMaxTorchIntensity(intensity: Float) {
        context.aureoleDataStore.edit { it[Keys.MAX_TORCH_INTENSITY] = intensity.coerceIn(0.2f, 1f) }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.aureoleDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun recordSessionCompletion(programId: String, minutesCompleted: Int) {
        context.aureoleDataStore.edit { prefs ->
            prefs[Keys.COMPLETED_SESSIONS_COUNT] = (prefs[Keys.COMPLETED_SESSIONS_COUNT] ?: 0) + 1
            prefs[Keys.TOTAL_MINUTES_COMPLETED] =
                (prefs[Keys.TOTAL_MINUTES_COMPLETED] ?: 0) + minutesCompleted.coerceAtLeast(1)
            prefs[Keys.LAST_COMPLETED_PROGRAM_ID] = programId
        }
    }
}
