package com.example.antiburnout

import com.example.antiburnout.model.Session
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Checks the JSON in mock-api/ still matches our data classes.
 * A typo in the mock data makes this test fail before it can break the app.
 */
class MockDataTest {

    private val json = Json { ignoreUnknownKeys = true }

    // Unit tests run inside the app/ folder, so the mock data is one level up
    private fun readMockFile(name: String) = File("../mock-api/$name").readText()

    @Test
    fun sessionsJson_parsesIntoSessions() {
        val sessions = json.decodeFromString<List<Session>>(readMockFile("sessions.json"))

        assertEquals(19, sessions.size)
        assertEquals(1, sessions.count { it.status == "active" })
    }

    @Test
    fun sessionsJson_everyAlertBelongsToItsSession() {
        val sessions = json.decodeFromString<List<Session>>(readMockFile("sessions.json"))

        assertTrue(sessions.all { session -> session.alerts.all { it.sessionId == session.id } })
    }
}
