package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.TemperatureUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "chemlab_prefs")

class LabPreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val TEMP_UNIT = stringPreferencesKey("temp_unit")
        val COMPLETED_EXPERIMENTS = stringSetPreferencesKey("completed_experiments")
        val DISCOVERED_REACTIONS = stringSetPreferencesKey("discovered_reactions")
    }

    val darkThemeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.DARK_THEME] ?: true
    }

    val tempUnitFlow: Flow<TemperatureUnit> = context.dataStore.data.map { prefs ->
        val name = prefs[Keys.TEMP_UNIT] ?: TemperatureUnit.CELSIUS.name
        runCatching { TemperatureUnit.valueOf(name) }.getOrDefault(TemperatureUnit.CELSIUS)
    }

    val completedExperimentsFlow: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.COMPLETED_EXPERIMENTS] ?: emptySet()
    }

    val discoveredReactionsFlow: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.DISCOVERED_REACTIONS] ?: emptySet()
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun cycleTempUnit(current: TemperatureUnit) {
        val next = when (current) {
            TemperatureUnit.CELSIUS -> TemperatureUnit.KELVIN
            TemperatureUnit.KELVIN -> TemperatureUnit.FAHRENHEIT
            TemperatureUnit.FAHRENHEIT -> TemperatureUnit.CELSIUS
        }
        context.dataStore.edit { it[Keys.TEMP_UNIT] = next.name }
    }

    suspend fun markExperimentCompleted(experimentId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_EXPERIMENTS] ?: emptySet()
            prefs[Keys.COMPLETED_EXPERIMENTS] = current + experimentId
        }
    }

    suspend fun recordDiscoveredReactions(reactionIds: Set<String>) {
        if (reactionIds.isEmpty()) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.DISCOVERED_REACTIONS] ?: emptySet()
            prefs[Keys.DISCOVERED_REACTIONS] = current + reactionIds
        }
    }
}
