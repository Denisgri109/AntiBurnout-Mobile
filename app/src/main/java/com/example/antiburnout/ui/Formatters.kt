package com.example.antiburnout.ui

import com.example.antiburnout.model.Session
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val dayFormatter = DateTimeFormatter.ofPattern("EEE d MMM")
private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

val Session.start: LocalDateTime get() = LocalDateTime.parse(startTime)

val Session.end: LocalDateTime? get() = endTime?.let { LocalDateTime.parse(it) }

val Session.day: LocalDate get() = start.toLocalDate()

val Session.isActive: Boolean get() = status == "active"

fun LocalDate.toDayLabel(): String = format(dayFormatter)

fun LocalDateTime.toTimeLabel(): String = format(timeFormatter)

/** Minutes as text: 45 -> "45 min", 60 -> "1h", 95 -> "1h 35m" */
fun formatMinutes(minutes: Int): String {
    val hours = minutes / 60
    val mins = minutes % 60
    return when {
        hours == 0 -> "$mins min"
        mins == 0 -> "${hours}h"
        else -> "${hours}h ${mins}m"
    }
}
