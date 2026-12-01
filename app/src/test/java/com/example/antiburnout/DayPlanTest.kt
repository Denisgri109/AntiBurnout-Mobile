package com.example.antiburnout

import com.example.antiburnout.ui.planner.DayPlan
import com.example.antiburnout.ui.planner.planDay
import org.junit.Assert.assertEquals
import org.junit.Test

class DayPlanTest {

    @Test
    fun planDay_sixHours_fifteenSessionsAndFourteenBreaks() {
        val dayPlan = planDay(workMinutes = 360, focusMinutes = 25, breakMinutes = 5)

        assertEquals(DayPlan(focusSessions = 15, breaks = 14, totalMinutes = 430), dayPlan)
    }

    @Test
    fun planDay_shortLastSession_roundsUp() {
        val dayPlan = planDay(workMinutes = 60, focusMinutes = 25, breakMinutes = 5)

        assertEquals(3, dayPlan.focusSessions)
        assertEquals(2, dayPlan.breaks)
    }

    @Test
    fun planDay_noHoursTyped_emptyPlan() {
        assertEquals(DayPlan(), planDay(workMinutes = 0, focusMinutes = 25, breakMinutes = 5))
    }
}
