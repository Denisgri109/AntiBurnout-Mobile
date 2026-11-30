package com.example.antiburnout.fake

import com.example.antiburnout.model.BreakIdea
import com.example.antiburnout.model.Session

object FakeDataSource {
    val sessions = listOf(
        Session(
            id = 1, userId = 1, startTime = "2026-12-03T09:00:00", endTime = "2026-12-03T10:00:00",
            durationMinutes = 60, presenceRatio = 0.9, status = "completed"
        ),
        Session(
            id = 2, userId = 1, startTime = "2026-12-04T09:00:00", endTime = null,
            durationMinutes = 30, presenceRatio = 0.8, status = "active"
        )
    )

    val breakIdeas = listOf(
        BreakIdea(1, "Neck rolls", "Stretch", 3, "Roll your neck slowly.", "url.1"),
        BreakIdea(2, "Eye rest", "Eyes", 1, "Look far away.", "url.2"),
        BreakIdea(3, "Box breathing", "Breathe", 4, "Breathe in for four.", "url.3")
    )
}
