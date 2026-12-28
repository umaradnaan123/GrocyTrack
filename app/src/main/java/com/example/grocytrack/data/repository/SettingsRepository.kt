package com.example.grocytrack.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val KEY_CURRENCY = stringPreferencesKey("currency_symbol")
        val KEY_DEFAULT_UNIT = stringPreferencesKey("default_unit")
        val KEY_THEME = stringPreferencesKey("app_theme")
        val KEY_SEARCH_HISTORY = stringPreferencesKey("search_history")
    }

    val currencyFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_CURRENCY] ?: "₹"
    }

    val defaultUnitFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_DEFAULT_UNIT] ?: "kg"
    }

    val themeFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_THEME] ?: "System"
    }

    val searchHistoryFlow: Flow<List<String>> = context.dataStore.data.map { preferences ->
        val raw = preferences[KEY_SEARCH_HISTORY] ?: ""
        if (raw.isBlank()) emptyList() else raw.split("|||").filter { it.isNotBlank() }
    }

    suspend fun setCurrency(currency: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_CURRENCY] = currency
        }
    }

    suspend fun setDefaultUnit(unit: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_DEFAULT_UNIT] = unit
        }
    }

    suspend fun setTheme(theme: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_THEME] = theme
        }
    }

    suspend fun addSearchHistory(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        context.dataStore.edit { preferences ->
            val current = preferences[KEY_SEARCH_HISTORY]?.split("|||")?.filter { it.isNotBlank() } ?: emptyList()
            val updated = (listOf(trimmed) + current.filter { !it.equals(trimmed, ignoreCase = true) }).take(10)
            preferences[KEY_SEARCH_HISTORY] = updated.joinToString("|||")
        }
    }

    suspend fun clearSearchHistory() {
        context.dataStore.edit { preferences ->
            preferences.remove(KEY_SEARCH_HISTORY)
        }
    }
}
