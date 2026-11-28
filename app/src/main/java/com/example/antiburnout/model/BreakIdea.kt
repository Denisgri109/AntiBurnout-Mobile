package com.example.antiburnout.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BreakIdea(
    val id: Int,
    val title: String,
    val category: String,
    @SerialName("duration_minutes") val durationMinutes: Int,
    val description: String,
    @SerialName("img_src") val imgSrc: String
)
