package com.example.antiburnout.fake

import com.example.antiburnout.data.SessionsRepository
import com.example.antiburnout.model.Session
import java.io.IOException

class FakeSessionsRepository(private val failWithNoInternet: Boolean = false) : SessionsRepository {
    override suspend fun getSessions(): List<Session> {
        if (failWithNoInternet) throw IOException("No internet")
        return FakeDataSource.sessions
    }
}
