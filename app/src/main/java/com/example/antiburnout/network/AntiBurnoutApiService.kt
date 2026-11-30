package com.example.antiburnout.network

import com.example.antiburnout.model.BreakIdea
import com.example.antiburnout.model.Session
import retrofit2.http.GET

/**
 * Downloads our mock desk data: the JSON files in the repo's mock-api folder.
 */
interface AntiBurnoutApiService {
    @GET("sessions.json")
    suspend fun getSessions(): List<Session>

    @GET("breaks.json")
    suspend fun getBreakIdeas(): List<BreakIdea>
}
