package com.example.antiburnout.data

import com.example.antiburnout.model.CheckIn
import kotlinx.coroutines.flow.Flow

interface CheckInsRepository {
    fun getAllCheckInsStream(): Flow<List<CheckIn>>

    suspend fun insertCheckIn(checkIn: CheckIn)

    suspend fun deleteCheckIn(checkIn: CheckIn)
}

class OfflineCheckInsRepository(private val checkInDao: CheckInDao) : CheckInsRepository {
    override fun getAllCheckInsStream(): Flow<List<CheckIn>> = checkInDao.getAllCheckIns()

    override suspend fun insertCheckIn(checkIn: CheckIn) = checkInDao.insert(checkIn)

    override suspend fun deleteCheckIn(checkIn: CheckIn) = checkInDao.delete(checkIn)
}
