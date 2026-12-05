package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cadenceDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "cadence_studio_prefs")

data class StudioSettings(
  val themePreference: ThemePreference = ThemePreference.DARK,
  val focusMinutes: Int = 25,
  val shortBreakMinutes: Int = 5,
  val longBreakMinutes: Int = 15,
  val autoAdvance: Boolean = true,
  val hapticsEnabled: Boolean = true,
  val keepScreenAwake: Boolean = true,
)

class StudioPreferencesRepository(private val context: Context) {

  private object Keys {
    val THEME = stringPreferencesKey("theme_preference")
    val FOCUS_MINUTES = intPreferencesKey("focus_minutes")
    val SHORT_BREAK_MINUTES = intPreferencesKey("short_break_minutes")
    val LONG_BREAK_MINUTES = intPreferencesKey("long_break_minutes")
    val AUTO_ADVANCE = booleanPreferencesKey("auto_advance")
    val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    val KEEP_SCREEN_AWAKE = booleanPreferencesKey("keep_screen_awake")
  }

  val settingsFlow: Flow<StudioSettings> =
    context.cadenceDataStore.data.map { prefs ->
      val themeName = prefs[Keys.THEME] ?: ThemePreference.DARK.name
      val theme =
        runCatching { ThemePreference.valueOf(themeName) }.getOrDefault(ThemePreference.DARK)
      StudioSettings(
        themePreference = theme,
        focusMinutes = (prefs[Keys.FOCUS_MINUTES] ?: 25).coerceIn(5, 90),
        shortBreakMinutes = (prefs[Keys.SHORT_BREAK_MINUTES] ?: 5).coerceIn(1, 30),
        longBreakMinutes = (prefs[Keys.LONG_BREAK_MINUTES] ?: 15).coerceIn(5, 45),
        autoAdvance = prefs[Keys.AUTO_ADVANCE] ?: true,
        hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
        keepScreenAwake = prefs[Keys.KEEP_SCREEN_AWAKE] ?: true,
      )
    }

  suspend fun setThemePreference(theme: ThemePreference) {
    context.cadenceDataStore.edit { it[Keys.THEME] = theme.name }
  }

  suspend fun setFocusMinutes(minutes: Int) {
    context.cadenceDataStore.edit { it[Keys.FOCUS_MINUTES] = minutes.coerceIn(5, 90) }
  }

  suspend fun setShortBreakMinutes(minutes: Int) {
    context.cadenceDataStore.edit { it[Keys.SHORT_BREAK_MINUTES] = minutes.coerceIn(1, 30) }
  }

  suspend fun setLongBreakMinutes(minutes: Int) {
    context.cadenceDataStore.edit { it[Keys.LONG_BREAK_MINUTES] = minutes.coerceIn(5, 45) }
  }

  suspend fun setAutoAdvance(enabled: Boolean) {
    context.cadenceDataStore.edit { it[Keys.AUTO_ADVANCE] = enabled }
  }

  suspend fun setHapticsEnabled(enabled: Boolean) {
    context.cadenceDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
  }

  suspend fun setKeepScreenAwake(enabled: Boolean) {
    context.cadenceDataStore.edit { it[Keys.KEEP_SCREEN_AWAKE] = enabled }
  }

  suspend fun resetDefaults() {
    context.cadenceDataStore.edit { it.clear() }
  }
}
