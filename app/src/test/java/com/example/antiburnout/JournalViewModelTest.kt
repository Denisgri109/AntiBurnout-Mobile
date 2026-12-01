package com.example.antiburnout

import com.example.antiburnout.fake.FakeCheckInsRepository
import com.example.antiburnout.model.CheckIn
import com.example.antiburnout.rules.TestDispatcherRule
import com.example.antiburnout.ui.journal.JournalViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class JournalViewModelTest {

    @get:Rule
    val testDispatcher = TestDispatcherRule()

    private val checkInsRepository = FakeCheckInsRepository()

    // Made inside each test, after the rule has set up the test dispatcher
    private fun createViewModel() = JournalViewModel(checkInsRepository = checkInsRepository)

    @Test
    fun journalViewModel_saveCheckIn_checkInSavedAndFormCleared() = runTest {
        val journalViewModel = createViewModel()
        journalViewModel.updateNewCheckIn(CheckIn(mood = 4, energy = 5, stress = 2, note = "Walked at lunch"))

        journalViewModel.saveCheckIn()

        val saved = checkInsRepository.savedCheckIns.single()
        assertEquals(4, saved.mood)
        assertEquals(5, saved.energy)
        assertEquals(2, saved.stress)
        assertEquals("Walked at lunch", saved.note)
        assertEquals(CheckIn(), journalViewModel.newCheckIn)
    }

    @Test
    fun journalViewModel_saveThenDelete_journalUiStateUpdated() = runTest {
        val journalViewModel = createViewModel()
        // The UI state only updates while something collects it, so collect it like the screen does
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            journalViewModel.journalUiState.collect()
        }

        journalViewModel.saveCheckIn()
        assertEquals(1, journalViewModel.journalUiState.value.checkIns.size)

        journalViewModel.deleteCheckIn(journalViewModel.journalUiState.value.checkIns.first())
        assertTrue(journalViewModel.journalUiState.value.checkIns.isEmpty())
    }
}
