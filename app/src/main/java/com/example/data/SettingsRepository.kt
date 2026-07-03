package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {
    private val THEME_MODE = booleanPreferencesKey("dark_mode")
    private val CURRENT_USER_ID = stringPreferencesKey("current_user_id")

    val isDarkMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[THEME_MODE] ?: true // Default dark mode
    }

    val currentUserId: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[CURRENT_USER_ID]
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[THEME_MODE] = enabled
        }
    }

    suspend fun setLoggedInUser(id: String?) {
        context.dataStore.edit { prefs ->
            if (id == null) {
                prefs.remove(CURRENT_USER_ID)
            } else {
                prefs[CURRENT_USER_ID] = id
            }
        }
    }
}
