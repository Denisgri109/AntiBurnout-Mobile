package com.example.antiburnout.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One sitting at the desk, as recorded by our AntiBurnout desk.
 * The fields match the `session` table in our UDP database.
 */
@Serializable
data class Session(
    val id: Int,
    @SerialName("user_id") val userId: Int,
    @SerialName("start_time") val startTime: String,
    @SerialName("end_time") val endTime: String? = null,
    @SerialName("duration_minutes") val durationMinutes: Int,
    @SerialName("presence_ratio") val presenceRatio: Double,
    val status: String,
    val alerts: List<Alert> = emptyList()
)

/**
 * A reminder the desk gave during a session (matches the `alert` table in our UDP database).
 */
@Serializable
data class Alert(
    val id: Int,
    @SerialName("session_id") val sessionId: Int,
    val timestamp: String,
    @SerialName("alert_type") val alertType: String,
    @SerialName("actuator_triggered") val actuatorTriggered: String? = null,
    val acknowledged: Boolean = false
)
