package com.example.antiburnout.fake

import com.example.antiburnout.data.BreaksRepository
import com.example.antiburnout.model.BreakIdea
import java.io.IOException

class FakeBreaksRepository(private val failWithNoInternet: Boolean = false) : BreaksRepository {
    override suspend fun getBreakIdeas(): List<BreakIdea> {
        if (failWithNoInternet) throw IOException("No internet")
        return FakeDataSource.breakIdeas
    }
}
