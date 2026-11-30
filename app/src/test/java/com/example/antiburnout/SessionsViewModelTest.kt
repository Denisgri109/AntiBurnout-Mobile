package com.example.antiburnout

import com.example.antiburnout.fake.FakeDataSource
import com.example.antiburnout.fake.FakeSessionsRepository
import com.example.antiburnout.rules.TestDispatcherRule
import com.example.antiburnout.ui.sessions.SessionsUiState
import com.example.antiburnout.ui.sessions.SessionsViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SessionsViewModelTest {

    @get:Rule
    val testDispatcher = TestDispatcherRule()

    @Test
    fun sessionsViewModel_getSessions_verifySessionsUiStateSuccessNewestFirst() = runTest {
        val sessionsViewModel = SessionsViewModel(sessionsRepository = FakeSessionsRepository())

        assertEquals(
            SessionsUiState.Success(FakeDataSource.sessions.reversed()),
            sessionsViewModel.sessionsUiState
        )
    }

    @Test
    fun sessionsViewModel_noInternet_verifySessionsUiStateError() = runTest {
        val sessionsViewModel = SessionsViewModel(
            sessionsRepository = FakeSessionsRepository(failWithNoInternet = true)
        )

        assertEquals(SessionsUiState.Error, sessionsViewModel.sessionsUiState)
    }
}
