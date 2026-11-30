package com.example.antiburnout.data

import com.example.antiburnout.model.Session
import com.example.antiburnout.network.AntiBurnoutApiService

interface SessionsRepository {
    suspend fun getSessions(): List<Session>
}

class NetworkSessionsRepository(
    private val antiBurnoutApiService: AntiBurnoutApiService
) : SessionsRepository {
    override suspend fun getSessions(): List<Session> = antiBurnoutApiService.getSessions()
}
