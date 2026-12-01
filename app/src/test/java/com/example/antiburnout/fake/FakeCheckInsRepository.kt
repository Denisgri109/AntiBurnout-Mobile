package com.example.antiburnout.fake

import com.example.antiburnout.data.CheckInsRepository
import com.example.antiburnout.model.CheckIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** A pretend repository that keeps check-ins in a list, newest first like the real DAO. */
class FakeCheckInsRepository : CheckInsRepository {
    private val checkIns = MutableStateFlow<List<CheckIn>>(emptyList())
    private var nextId = 1

    val savedCheckIns: List<CheckIn> get() = checkIns.value

    override fun getAllCheckInsStream(): Flow<List<CheckIn>> = checkIns

    override suspend fun insertCheckIn(checkIn: CheckIn) {
        checkIns.value = listOf(checkIn.copy(id = nextId++)) + checkIns.value
    }

    override suspend fun deleteCheckIn(checkIn: CheckIn) {
        checkIns.value = checkIns.value - checkIn
    }
}
