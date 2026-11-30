package com.example.antiburnout

import com.example.antiburnout.fake.FakeBreaksRepository
import com.example.antiburnout.fake.FakeDataSource
import com.example.antiburnout.rules.TestDispatcherRule
import com.example.antiburnout.ui.breaks.BreaksUiState
import com.example.antiburnout.ui.breaks.BreaksViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BreaksViewModelTest {

    @get:Rule
    val testDispatcher = TestDispatcherRule()

    @Test
    fun breaksViewModel_getBreakIdeas_verifyBreaksUiStateSuccess() = runTest {
        val breaksViewModel = BreaksViewModel(breaksRepository = FakeBreaksRepository())

        assertEquals(BreaksUiState.Success(FakeDataSource.breakIdeas), breaksViewModel.breaksUiState)
    }

    @Test
    fun breaksViewModel_noInternet_verifyBreaksUiStateError() = runTest {
        val breaksViewModel = BreaksViewModel(
            breaksRepository = FakeBreaksRepository(failWithNoInternet = true)
        )

        assertEquals(BreaksUiState.Error, breaksViewModel.breaksUiState)
    }

    @Test
    fun breaksViewModel_selectCategory_verifySelectedCategory() = runTest {
        val breaksViewModel = BreaksViewModel(breaksRepository = FakeBreaksRepository())

        breaksViewModel.selectCategory("Eyes")
        assertEquals("Eyes", breaksViewModel.selectedCategory)

        breaksViewModel.selectCategory(null)
        assertEquals(null, breaksViewModel.selectedCategory)
    }

    @Test
    fun breaksViewModel_startThenPauseTimer_verifyCountdownStops() = runTest {
        val breaksViewModel = BreaksViewModel(breaksRepository = FakeBreaksRepository())
        breaksViewModel.openBreak(FakeDataSource.breakIdeas[1])

        breaksViewModel.startTimer()
        advanceTimeBy(3_000)
        runCurrent()
        assertTrue(breaksViewModel.isTimerRunning)
        assertEquals(57, breaksViewModel.breakTimer?.secondsLeft)

        breaksViewModel.pauseTimer()
        advanceTimeBy(5_000)
        runCurrent()
        assertFalse(breaksViewModel.isTimerRunning)
        assertEquals(57, breaksViewModel.breakTimer?.secondsLeft)
    }

    @Test
    fun breaksViewModel_openSameBreakAgain_verifyTimerKept() = runTest {
        val breaksViewModel = BreaksViewModel(breaksRepository = FakeBreaksRepository())
        breaksViewModel.openBreak(FakeDataSource.breakIdeas[1])
        val firstTimer = breaksViewModel.breakTimer

        breaksViewModel.openBreak(FakeDataSource.breakIdeas[1])

        assertTrue(firstTimer === breaksViewModel.breakTimer)
    }
}
