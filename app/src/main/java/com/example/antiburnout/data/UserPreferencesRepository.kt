package com.example.antiburnout.data

import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

data class UserPreferences(
    val name: String = "",
    val focusMinutes: Int = 25,
    val breakMinutes: Int = 5,
    val dailyLimitMinutes: Int = 480,
    val darkMode: Boolean = false
)

/** Saves everything from the Settings screen on the phone, using DataStore. */
class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {

    private companion object {
        val NAME = stringPreferencesKey("name")
        val FOCUS_MINUTES = intPreferencesKey("focus_minutes")
        val BREAK_MINUTES = intPreferencesKey("break_minutes")
        val DAILY_LIMIT_MINUTES = intPreferencesKey("daily_limit_minutes")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        const val TAG = "UserPreferencesRepo"
    }

    val userPreferences: Flow<UserPreferences> = dataStore.data
        .catch {
            if (it is IOException) {
                Log.e(TAG, "Error reading preferences.", it)
                emit(emptyPreferences())
            } else {
                throw it
            }
        }
        .map { preferences ->
            val defaults = UserPreferences()
            UserPreferences(
                name = preferences[NAME] ?: defaults.name,
                focusMinutes = preferences[FOCUS_MINUTES] ?: defaults.focusMinutes,
                breakMinutes = preferences[BREAK_MINUTES] ?: defaults.breakMinutes,
                dailyLimitMinutes = preferences[DAILY_LIMIT_MINUTES] ?: defaults.dailyLimitMinutes,
                darkMode = preferences[DARK_MODE] ?: defaults.darkMode
            )
        }

    suspend fun saveName(name: String) {
        dataStore.edit { preferences -> preferences[NAME] = name }
    }

    suspend fun saveFocusMinutes(minutes: Int) {
        dataStore.edit { preferences -> preferences[FOCUS_MINUTES] = minutes }
    }

    suspend fun saveBreakMinutes(minutes: Int) {
        dataStore.edit { preferences -> preferences[BREAK_MINUTES] = minutes }
    }

    suspend fun saveDailyLimitMinutes(minutes: Int) {
        dataStore.edit { preferences -> preferences[DAILY_LIMIT_MINUTES] = minutes }
    }

    suspend fun saveDarkMode(darkMode: Boolean) {
        dataStore.edit { preferences -> preferences[DARK_MODE] = darkMode }
    }
}
