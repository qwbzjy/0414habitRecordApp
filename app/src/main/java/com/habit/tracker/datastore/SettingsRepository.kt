package com.habit.tracker.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

/**
 * 应用设置
 */
data class AppSettings(
    val globalRemindEnabled: Boolean = false,
    val defaultRemindTime: String = "08:00",
    val startWeekDay: Int = 1, // 1=周一，7=周日
    val darkMode: String = "system" // system, light, dark
)

class SettingsRepository(private val context: Context) {

    private object PreferencesKeys {
        val GLOBAL_REMIND_ENABLED = booleanPreferencesKey("global_remind_enabled")
        val DEFAULT_REMIND_TIME = stringPreferencesKey("default_remind_time")
        val START_WEEK_DAY = intPreferencesKey("start_week_day")
        val DARK_MODE = stringPreferencesKey("dark_mode")
    }
    
    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { preferences ->
        AppSettings(
            globalRemindEnabled = preferences[PreferencesKeys.GLOBAL_REMIND_ENABLED] ?: false,
            defaultRemindTime = preferences[PreferencesKeys.DEFAULT_REMIND_TIME] ?: "08:00",
            startWeekDay = preferences[PreferencesKeys.START_WEEK_DAY] ?: 1,
            darkMode = preferences[PreferencesKeys.DARK_MODE] ?: "system"
        )
    }
    
    suspend fun updateGlobalRemindEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.GLOBAL_REMIND_ENABLED] = enabled
        }
    }
    
    suspend fun updateDefaultRemindTime(time: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DEFAULT_REMIND_TIME] = time
        }
    }
    
    suspend fun updateStartWeekDay(day: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.START_WEEK_DAY] = day
        }
    }
    
    suspend fun updateDarkMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DARK_MODE] = mode
        }
    }
}
