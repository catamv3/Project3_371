package com.example.project3.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project3.data.repository.SettingsRepository
import com.example.project3.data.repository.ThemePreference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel to hold UI state for the Settings screen.
 */
class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _soundEnabled = MutableStateFlow(true)
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    private val _themePreference = MutableStateFlow(ThemePreference.SYSTEM)
    val themePreference: StateFlow<ThemePreference> = _themePreference.asStateFlow()

    private val _logoutDialogVisible = MutableStateFlow(false)
    val logoutDialogVisible: StateFlow<Boolean> = _logoutDialogVisible.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.soundEnabledFlow.collect { _soundEnabled.value = it }
        }
        viewModelScope.launch {
            settingsRepository.themePreferenceFlow.collect { _themePreference.value = it }
        }
    }

    fun toggleSound(enabled: Boolean) {
        _soundEnabled.value = enabled
        viewModelScope.launch {
            settingsRepository.setSoundEnabled(enabled)
        }
    }

    fun updateTheme(themePreference: ThemePreference) {
        _themePreference.value = themePreference
        viewModelScope.launch {
            settingsRepository.setThemePreference(themePreference)
        }
    }

    fun showLogoutDialog() {
        _logoutDialogVisible.value = true
    }

    fun hideLogoutDialog() {
        _logoutDialogVisible.value = false
    }
}
