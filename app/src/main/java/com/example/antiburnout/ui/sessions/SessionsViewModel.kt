package com.example.antiburnout.ui.sessions

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.antiburnout.AntiBurnoutApplication
import com.example.antiburnout.data.SessionsRepository
import com.example.antiburnout.model.Session
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

private const val TAG = "SessionsViewModel"

sealed interface SessionsUiState {
    data class Success(val sessions: List<Session>) : SessionsUiState
    object Error : SessionsUiState
    object Loading : SessionsUiState
}

class SessionsViewModel(private val sessionsRepository: SessionsRepository) : ViewModel() {

    var sessionsUiState: SessionsUiState by mutableStateOf(SessionsUiState.Loading)
        private set

    init {
        getSessions()
    }

    fun getSessions() {
        viewModelScope.launch {
            sessionsUiState = SessionsUiState.Loading
            sessionsUiState = try {
                val sessions = sessionsRepository.getSessions().sortedByDescending { it.startTime }
                Log.d(TAG, "Loaded ${sessions.size} sessions from the desk")
                SessionsUiState.Success(sessions)
            } catch (e: IOException) {
                Log.e(TAG, "No connection to the desk data", e)
                SessionsUiState.Error
            } catch (e: HttpException) {
                Log.e(TAG, "Desk data request failed with HTTP ${e.code()}", e)
                SessionsUiState.Error
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as AntiBurnoutApplication)
                SessionsViewModel(sessionsRepository = application.container.sessionsRepository)
            }
        }
    }
}
