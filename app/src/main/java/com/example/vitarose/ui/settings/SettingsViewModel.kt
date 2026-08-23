package com.example.vitarose.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.vitarose.data.preferences.ContentSection
import com.example.vitarose.data.preferences.UserPreferences
import com.example.vitarose.data.repository.PreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Expone preferencias como StateFlow y delega su persistencia al Repository.
 * viewModelScope mantiene las escrituras asíncronas ligadas al ciclo de vida del ViewModel.
 */
class SettingsViewModel(private val repository: PreferencesRepository) : ViewModel() {
    val preferences: StateFlow<UserPreferences> = repository.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserPreferences()
    )

    fun setDarkMode(enabled: Boolean) = viewModelScope.launch { repository.setDarkMode(enabled) }
    fun setDefaultSection(section: ContentSection) = viewModelScope.launch { repository.setDefaultSection(section) }
    fun setRememberLastSection(enabled: Boolean) = viewModelScope.launch { repository.setRememberLastSection(enabled) }

    fun selectHomeSection(section: ContentSection) {
        if (preferences.value.rememberLastSection) {
            viewModelScope.launch { repository.setLastSection(section) }
        }
    }

    class Factory(private val repository: PreferencesRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(SettingsViewModel::class.java))
            return SettingsViewModel(repository) as T
        }
    }
}
