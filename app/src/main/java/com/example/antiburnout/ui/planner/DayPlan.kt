package com.example.antiburnout.ui.planner

import kotlin.math.ceil

data class DayPlan(
    val focusSessions: Int = 0,
    val breaks: Int = 0,
    val totalMinutes: Int = 0
)

/**
 * Splits [workMinutes] into focus sessions with a short break between each one.
 * It's plain maths like calculateTip() in Tip Time, so it's easy to test.
 */
fun planDay(workMinutes: Int, focusMinutes: Int, breakMinutes: Int): DayPlan {
    if (workMinutes <= 0 || focusMinutes <= 0) return DayPlan()

    // Round up, because the last session can be shorter than the rest
    val focusSessions = ceil(workMinutes / focusMinutes.toDouble()).toInt()
    val breaks = focusSessions - 1
    return DayPlan(
        focusSessions = focusSessions,
        breaks = breaks,
        totalMinutes = workMinutes + breaks * breakMinutes
    )
}
