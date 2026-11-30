package com.example.antiburnout.ui.breaks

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
import com.example.antiburnout.data.BreaksRepository
import com.example.antiburnout.model.BreakIdea
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

private const val TAG = "BreaksViewModel"

sealed interface BreaksUiState {
    data class Success(val breakIdeas: List<BreakIdea>) : BreaksUiState
    object Error : BreaksUiState
    object Loading : BreaksUiState
}

class BreaksViewModel(private val breaksRepository: BreaksRepository) : ViewModel() {

    var breaksUiState: BreaksUiState by mutableStateOf(BreaksUiState.Loading)
        private set

    /** The category chip that is ticked, or null for "All". */
    var selectedCategory: String? by mutableStateOf(null)
        private set

    // The timer lives in the ViewModel so it keeps counting when you turn the phone
    var breakTimer: BreakTimer? by mutableStateOf(null)
        private set

    var isTimerRunning by mutableStateOf(false)
        private set

    private var timerJob: Job? = null

    init {
        getBreakIdeas()
    }

    fun getBreakIdeas() {
        viewModelScope.launch {
            breaksUiState = BreaksUiState.Loading
            breaksUiState = try {
                val breakIdeas = breaksRepository.getBreakIdeas()
                Log.d(TAG, "Loaded ${breakIdeas.size} break ideas")
                BreaksUiState.Success(breakIdeas)
            } catch (e: IOException) {
                Log.e(TAG, "No connection while loading break ideas", e)
                BreaksUiState.Error
            } catch (e: HttpException) {
                Log.e(TAG, "Break ideas request failed with HTTP ${e.code()}", e)
                BreaksUiState.Error
            }
        }
    }

    fun selectCategory(category: String?) {
        selectedCategory = category
    }

    fun openBreak(breakIdea: BreakIdea) {
        // Opening the same break again carries on where the timer was
        if (breakTimer?.breakIdea == breakIdea) return
        pauseTimer()
        breakTimer = BreakTimer(breakIdea)
    }

    fun startTimer() {
        val timer = breakTimer ?: return
        if (timer.isFinished) timer.reset()
        isTimerRunning = true
        Log.d(TAG, "Break started: ${timer.breakIdea.title}")
        timerJob = viewModelScope.launch {
            timer.run()
            isTimerRunning = false
            Log.d(TAG, "Break finished: ${timer.breakIdea.title}")
        }
    }

    fun pauseTimer() {
        timerJob?.cancel()
        isTimerRunning = false
    }

    fun resetTimer() {
        pauseTimer()
        breakTimer?.reset()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as AntiBurnoutApplication)
                BreaksViewModel(breaksRepository = application.container.breaksRepository)
            }
        }
    }
}
