package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.portfolioPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "portfolio_settings"
)

class ThemePreferences(private val context: Context) {

    private val darkModeKey = booleanPreferencesKey("is_dark_mode")

    val isDarkModeFlow: Flow<Boolean?> = context.portfolioPreferencesDataStore.data.map { prefs ->
        prefs[darkModeKey]
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.portfolioPreferencesDataStore.edit { prefs ->
            prefs[darkModeKey] = enabled
        }
    }
}
