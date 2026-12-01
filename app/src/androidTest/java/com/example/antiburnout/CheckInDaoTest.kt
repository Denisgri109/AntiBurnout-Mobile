package com.example.antiburnout

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.antiburnout.data.AntiBurnoutDatabase
import com.example.antiburnout.data.CheckInDao
import com.example.antiburnout.model.CheckIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CheckInDaoTest {

    private lateinit var checkInDao: CheckInDao
    private lateinit var antiBurnoutDatabase: AntiBurnoutDatabase

    private val morningCheckIn = CheckIn(1, timestamp = 1_000L, mood = 2, energy = 2, stress = 4, note = "Long morning")
    private val eveningCheckIn = CheckIn(2, timestamp = 2_000L, mood = 4, energy = 4, stress = 2)

    @Before
    fun createDb() {
        val context: Context = ApplicationProvider.getApplicationContext()
        // A throwaway database that only lives in memory, so each test starts empty
        antiBurnoutDatabase = Room.inMemoryDatabaseBuilder(context, AntiBurnoutDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        checkInDao = antiBurnoutDatabase.checkInDao()
    }

    @After
    fun closeDb() {
        antiBurnoutDatabase.close()
    }

    @Test
    fun daoInsert_checkInsComeBackNewestFirst() = runBlocking {
        checkInDao.insert(morningCheckIn)
        checkInDao.insert(eveningCheckIn)

        val allCheckIns = checkInDao.getAllCheckIns().first()

        assertEquals(listOf(eveningCheckIn, morningCheckIn), allCheckIns)
    }

    @Test
    fun daoDelete_checkInRemoved() = runBlocking {
        checkInDao.insert(morningCheckIn)

        checkInDao.delete(morningCheckIn)

        assertTrue(checkInDao.getAllCheckIns().first().isEmpty())
    }
}
