package com.example.antiburnout.ui.journal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.antiburnout.AntiBurnoutApplication
import com.example.antiburnout.data.CheckInsRepository
import com.example.antiburnout.model.CheckIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class JournalUiState(val checkIns: List<CheckIn> = listOf())

class JournalViewModel(private val checkInsRepository: CheckInsRepository) : ViewModel() {

    // Room sends a new list every time a check-in is added or deleted
    val journalUiState: StateFlow<JournalUiState> =
        checkInsRepository.getAllCheckInsStream()
            .map { JournalUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = JournalUiState()
            )

    // What you've filled in so far on the New check-in screen
    var newCheckIn by mutableStateOf(CheckIn())
        private set

    fun updateNewCheckIn(checkIn: CheckIn) {
        newCheckIn = checkIn
    }

    fun saveCheckIn() {
        val checkIn = newCheckIn.copy(timestamp = System.currentTimeMillis())
        viewModelScope.launch {
            checkInsRepository.insertCheckIn(checkIn)
        }
        newCheckIn = CheckIn()
    }

    fun deleteCheckIn(checkIn: CheckIn) {
        viewModelScope.launch {
            checkInsRepository.deleteCheckIn(checkIn)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as AntiBurnoutApplication)
                JournalViewModel(checkInsRepository = application.container.checkInsRepository)
            }
        }
    }
}
