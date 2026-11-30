package com.example.antiburnout

import com.example.antiburnout.fake.FakeDataSource
import com.example.antiburnout.ui.breaks.BreakTimer
import com.example.antiburnout.ui.breaks.isFinished
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BreakTimerTest {
    // "Eye rest" lasts 1 minute, so 60 ticks
    private val breakTimer = BreakTimer(breakIdea = FakeDataSource.breakIdeas[1])

    @Test
    fun breakTimer_started_secondsLeftGoesDown() = runTest {
        launch { breakTimer.run() }
        advanceTimeBy(breakTimer.tickMillis)
        runCurrent()
        assertEquals(59, breakTimer.secondsLeft)
    }

    @Test
    fun breakTimer_finished_reachesZero() = runTest {
        launch { breakTimer.run() }
        advanceTimeBy(breakTimer.totalSeconds * breakTimer.tickMillis)
        runCurrent()
        assertEquals(0, breakTimer.secondsLeft)
        assertTrue(breakTimer.isFinished)
    }

    @Test
    fun breakTimer_paused_secondsLeftStops() = runTest {
        val timerJob = launch { breakTimer.run() }
        advanceTimeBy(10 * breakTimer.tickMillis)
        runCurrent()
        timerJob.cancelAndJoin()
        assertEquals(50, breakTimer.secondsLeft)
    }

    @Test
    fun breakTimer_reset_startsAgainFromFull() = runTest {
        val timerJob = launch { breakTimer.run() }
        advanceTimeBy(10 * breakTimer.tickMillis)
        runCurrent()
        timerJob.cancelAndJoin()
        breakTimer.reset()
        assertEquals(60, breakTimer.secondsLeft)
    }

    @Test(expected = IllegalArgumentException::class)
    fun breakTimer_zeroMinuteBreak_exceptionThrown() {
        BreakTimer(breakIdea = FakeDataSource.breakIdeas[0].copy(durationMinutes = 0))
    }
}
