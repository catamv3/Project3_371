package com.example.project3.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemePreference { SYSTEM, LIGHT, DARK }

/**
 * Repository for app settings backed by DataStore.
 */
class SettingsRepository(
    private val dataStore: DataStore<Preferences>
) {

    val soundEnabledFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[SOUND_ENABLED_KEY] ?: true
    }

    val themePreferenceFlow: Flow<ThemePreference> = dataStore.data.map { prefs ->
        prefs[THEME_PREF_KEY]?.let { runCatching { ThemePreference.valueOf(it) }.getOrNull() }
            ?: ThemePreference.SYSTEM
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { it[SOUND_ENABLED_KEY] = enabled }
    }

    suspend fun setThemePreference(themePreference: ThemePreference) {
        dataStore.edit { it[THEME_PREF_KEY] = themePreference.name }
    }

    private companion object {
        val SOUND_ENABLED_KEY = booleanPreferencesKey("sound_enabled")
        val THEME_PREF_KEY = stringPreferencesKey("theme_preference")
    }
}
