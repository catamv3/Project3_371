package com.example.project3.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.project3.data.repository.GameProgressRepository
import com.example.project3.data.repository.SettingsRepository
import com.example.project3.data.repository.UserRepository

/**
 * Factory class for creating ViewModels with constructor parameters.
 * Required because ViewModels need repository dependencies.
 *
 * @property userRepository Repository for user operations
 * @property gameProgressRepository Repository for game progress operations
 */
class ViewModelFactory(
    private val userRepository: UserRepository,
    private val gameProgressRepository: GameProgressRepository,
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(userRepository) as T
            }
            modelClass.isAssignableFrom(GameViewModel::class.java) -> {
                GameViewModel(gameProgressRepository) as T
            }
            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> {
                ProfileViewModel(userRepository, gameProgressRepository) as T
            }
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                SettingsViewModel(settingsRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
