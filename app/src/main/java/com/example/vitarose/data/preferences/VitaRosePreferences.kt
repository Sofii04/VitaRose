package com.example.vitarose.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.vitaRoseDataStore by preferencesDataStore(name = "vitarose_preferences")

/**
 * Fuente de datos local basada en Preferences DataStore.
 *
 * DataStore escribe de forma asíncrona y expone un Flow: cada cambio persistido genera
 * un nuevo UserPreferences sin que la UI tenga que consultar archivos manualmente.
 */
class VitaRosePreferences(private val context: Context) {
    private object Keys {
        val darkMode = booleanPreferencesKey("dark_mode")
        val defaultSection = stringPreferencesKey("default_section")
        val rememberLastSection = booleanPreferencesKey("remember_last_section")
        val lastSection = stringPreferencesKey("last_section")
    }

    val preferences: Flow<UserPreferences> = context.vitaRoseDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { values ->
            UserPreferences(
                darkMode = values[Keys.darkMode] ?: false,
                defaultSection = values[Keys.defaultSection].toSection(ContentSection.BOTH),
                rememberLastSection = values[Keys.rememberLastSection] ?: true,
                lastSection = values[Keys.lastSection].toSection(ContentSection.MEALS)
            )
        }

    suspend fun setDarkMode(enabled: Boolean) { context.vitaRoseDataStore.edit { it[Keys.darkMode] = enabled } }
    suspend fun setDefaultSection(section: ContentSection) { context.vitaRoseDataStore.edit { it[Keys.defaultSection] = section.name } }
    suspend fun setRememberLastSection(enabled: Boolean) { context.vitaRoseDataStore.edit { it[Keys.rememberLastSection] = enabled } }
    suspend fun setLastSection(section: ContentSection) { context.vitaRoseDataStore.edit { it[Keys.lastSection] = section.name } }

    private fun String?.toSection(fallback: ContentSection): ContentSection =
        this?.let { stored -> ContentSection.entries.firstOrNull { it.name == stored } } ?: fallback
}
