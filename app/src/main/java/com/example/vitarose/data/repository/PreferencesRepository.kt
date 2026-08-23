package com.example.vitarose.data.repository

import com.example.vitarose.data.preferences.ContentSection
import com.example.vitarose.data.preferences.UserPreferences
import com.example.vitarose.data.preferences.VitaRosePreferences
import kotlinx.coroutines.flow.Flow

/** Abstrae las claves y operaciones de DataStore para mantenerlas fuera del ViewModel. */
class PreferencesRepository(private val dataSource: VitaRosePreferences) {
    val preferences: Flow<UserPreferences> = dataSource.preferences
    suspend fun setDarkMode(enabled: Boolean) = dataSource.setDarkMode(enabled)
    suspend fun setDefaultSection(section: ContentSection) = dataSource.setDefaultSection(section)
    suspend fun setRememberLastSection(enabled: Boolean) = dataSource.setRememberLastSection(enabled)
    suspend fun setLastSection(section: ContentSection) = dataSource.setLastSection(section)
}
