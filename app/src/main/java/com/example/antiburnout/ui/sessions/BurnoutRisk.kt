package com.example.antiburnout.ui.sessions

import com.example.antiburnout.model.Session

enum class RiskLevel { Low, Medium, High }

/**
 * A day's burnout risk score out of 100, made of three parts:
 * - desk time compared with your daily limit (up to 50 points)
 * - 10 points for each alert you ignored (up to 30)
 * - 1 point for every 3 minutes your longest session went past an hour (up to 20)
 */
fun burnoutScore(daySessions: List<Session>, dailyLimitMinutes: Int): Int {
    if (daySessions.isEmpty() || dailyLimitMinutes <= 0) return 0

    val deskMinutes = daySessions.sumOf { it.durationMinutes }
    val ignoredAlerts = daySessions.sumOf { session -> session.alerts.count { !it.acknowledged } }
    val longestSession = daySessions.maxOf { it.durationMinutes }

    val deskTimePoints = (deskMinutes * 50 / dailyLimitMinutes).coerceAtMost(50)
    val ignoredAlertPoints = (ignoredAlerts * 10).coerceAtMost(30)
    val longSittingPoints = ((longestSession - 60) / 3).coerceIn(0, 20)
    return deskTimePoints + ignoredAlertPoints + longSittingPoints
}

fun riskLevel(score: Int): RiskLevel = when {
    score >= 70 -> RiskLevel.High
    score >= 40 -> RiskLevel.Medium
    else -> RiskLevel.Low
}
