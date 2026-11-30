package com.example.antiburnout.fake

import com.example.antiburnout.data.SessionsRepository
import com.example.antiburnout.model.Session
import java.io.IOException

object FakeDataSource {
    val sessions = listOf(
        Session(
            id = 1, userId = 1, startTime = "2026-12-03T09:00:00", endTime = "2026-12-03T10:00:00",
            durationMinutes = 60, presenceRatio = 0.9, status = "completed"
        ),
        Session(
            id = 2, userId = 1, startTime = "2026-12-04T09:00:00", endTime = null,
            durationMinutes = 30, presenceRatio = 0.8, status = "active"
        )
    )
}

class FakeSessionsRepository(private val failWithNoInternet: Boolean = false) : SessionsRepository {
    override suspend fun getSessions(): List<Session> {
        if (failWithNoInternet) throw IOException("No internet")
        return FakeDataSource.sessions
    }
}
