package com.example.climbdiary.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class SettingsRepository(private val dataStore: DataStore<Preferences>) {
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val showCalendarMarkersKey = booleanPreferencesKey("show_calendar_markers")
    private val textSizeKey = floatPreferencesKey("text_size_sp")
    private val fontOptionKey = stringPreferencesKey("font_option")
    private val customFontUriKey = stringPreferencesKey("custom_font_uri")

    val settings: Flow<UserSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val themeMode = preferences[themeModeKey]
                ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM
            val showMarkers = preferences[showCalendarMarkersKey] ?: true
            val textSize = preferences[textSizeKey] ?: 16f
            val fontOption = preferences[fontOptionKey]
                ?.let { runCatching { FontOption.valueOf(it) }.getOrNull() }
                ?: FontOption.SYSTEM
            val customFontUri = preferences[customFontUriKey]
            UserSettings(
                themeMode = themeMode,
                showCalendarMarkers = showMarkers,
                textSizeSp = textSize,
                fontOption = fontOption,
                customFontUri = customFontUri
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { prefs ->
            prefs[themeModeKey] = mode.name
        }
    }

    suspend fun setShowCalendarMarkers(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[showCalendarMarkersKey] = enabled
        }
    }

    suspend fun setTextSizeSp(sizeSp: Float) {
        dataStore.edit { prefs ->
            prefs[textSizeKey] = sizeSp
        }
    }

    suspend fun setFontOption(option: FontOption) {
        dataStore.edit { prefs ->
            prefs[fontOptionKey] = option.name
        }
    }

    suspend fun setCustomFontUri(uri: String?) {
        dataStore.edit { prefs ->
            if (uri.isNullOrBlank()) {
                prefs.remove(customFontUriKey)
            } else {
                prefs[customFontUriKey] = uri
            }
        }
    }
}
