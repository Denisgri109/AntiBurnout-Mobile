package com.example.antiburnout.ui.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.antiburnout.AntiBurnoutApplication
import com.example.antiburnout.data.UserPreferences
import com.example.antiburnout.data.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val userPreferences: StateFlow<UserPreferences> =
        userPreferencesRepository.userPreferences.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences()
        )

    // The name box shows what you type straight away, and saving happens in the background
    var nameInput by mutableStateOf("")
        private set

    init {
        viewModelScope.launch {
            nameInput = userPreferencesRepository.userPreferences.first().name
        }
    }

    fun updateName(name: String) {
        nameInput = name
        viewModelScope.launch { userPreferencesRepository.saveName(name) }
    }

    fun updateFocusMinutes(minutes: Int) {
        viewModelScope.launch { userPreferencesRepository.saveFocusMinutes(minutes) }
    }

    fun updateBreakMinutes(minutes: Int) {
        viewModelScope.launch { userPreferencesRepository.saveBreakMinutes(minutes) }
    }

    fun updateDailyLimitMinutes(minutes: Int) {
        viewModelScope.launch { userPreferencesRepository.saveDailyLimitMinutes(minutes) }
    }

    fun updateDarkMode(darkMode: Boolean) {
        viewModelScope.launch { userPreferencesRepository.saveDarkMode(darkMode) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as AntiBurnoutApplication)
                SettingsViewModel(application.container.userPreferencesRepository)
            }
        }
    }
}
