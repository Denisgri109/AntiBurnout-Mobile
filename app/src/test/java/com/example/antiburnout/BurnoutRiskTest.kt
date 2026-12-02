package com.example.antiburnout

import com.example.antiburnout.model.Alert
import com.example.antiburnout.model.Session
import com.example.antiburnout.ui.sessions.RiskLevel
import com.example.antiburnout.ui.sessions.burnoutScore
import com.example.antiburnout.ui.sessions.riskLevel
import org.junit.Assert.assertEquals
import org.junit.Test

class BurnoutRiskTest {

    private fun session(minutes: Int, alerts: List<Alert> = listOf()) = Session(
        id = 1, userId = 1, startTime = "2026-12-04T09:00:00", durationMinutes = minutes,
        presenceRatio = 0.9, status = "completed", alerts = alerts
    )

    private fun alert(acknowledged: Boolean) =
        Alert(id = 1, sessionId = 1, timestamp = "2026-12-04T09:30:00", alertType = "long_sitting", acknowledged = acknowledged)

    @Test
    fun burnoutScore_shortCalmDay_lowRisk() {
        val score = burnoutScore(listOf(session(minutes = 45)), dailyLimitMinutes = 480)

        assertEquals(4, score)
        assertEquals(RiskLevel.Low, riskLevel(score))
    }

    @Test
    fun burnoutScore_longDayWithIgnoredAlerts_highRisk() {
        val daySessions = listOf(
            session(minutes = 300, alerts = listOf(alert(false), alert(false), alert(false))),
            session(minutes = 240)
        )
        val score = burnoutScore(daySessions, dailyLimitMinutes = 480)

        assertEquals(100, score)
        assertEquals(RiskLevel.High, riskLevel(score))
    }

    @Test
    fun burnoutScore_takenBreaks_notCounted() {
        val daySessions = listOf(session(minutes = 30, alerts = listOf(alert(true), alert(false))))

        // 3 points for desk time + 10 for the one ignored alert
        assertEquals(13, burnoutScore(daySessions, dailyLimitMinutes = 480))
    }
}
