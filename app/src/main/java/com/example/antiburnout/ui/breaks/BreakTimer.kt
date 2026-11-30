package com.example.antiburnout.ui.breaks

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.antiburnout.model.BreakIdea
import kotlinx.coroutines.delay

/**
 * Counts a break down one second at a time.
 * Works like RaceParticipant from the Race Tracker codelab.
 */
class BreakTimer(
    val breakIdea: BreakIdea,
    val tickMillis: Long = 1000L
) {
    val totalSeconds = breakIdea.durationMinutes * 60

    init {
        require(totalSeconds > 0) { "durationMinutes=${breakIdea.durationMinutes}; must be > 0" }
    }

    var secondsLeft by mutableStateOf(totalSeconds)
        private set

    suspend fun run() {
        while (secondsLeft > 0) {
            delay(tickMillis)
            secondsLeft--
        }
    }

    fun reset() {
        secondsLeft = totalSeconds
    }
}

val BreakTimer.progressFactor: Float
    get() = secondsLeft / totalSeconds.toFloat()

val BreakTimer.isFinished: Boolean
    get() = secondsLeft == 0
