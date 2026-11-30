package com.example.antiburnout.data

import com.example.antiburnout.model.BreakIdea
import com.example.antiburnout.network.AntiBurnoutApiService

interface BreaksRepository {
    suspend fun getBreakIdeas(): List<BreakIdea>
}

class NetworkBreaksRepository(
    private val antiBurnoutApiService: AntiBurnoutApiService
) : BreaksRepository {
    override suspend fun getBreakIdeas(): List<BreakIdea> = antiBurnoutApiService.getBreakIdeas()
}
