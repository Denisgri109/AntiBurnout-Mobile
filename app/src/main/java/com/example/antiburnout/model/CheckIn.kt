package com.example.antiburnout.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One journal check-in, saved on the phone with Room.
 * Mood, energy and stress are scores from 1 to 5. A new check-in starts in the middle, at 3.
 */
@Entity(tableName = "check_ins")
data class CheckIn(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val timestamp: Long = 0,
    val mood: Int = 3,
    val energy: Int = 3,
    val stress: Int = 3,
    val note: String = ""
)
