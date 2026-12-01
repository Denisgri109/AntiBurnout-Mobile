package com.example.antiburnout.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.antiburnout.model.CheckIn

@Database(entities = [CheckIn::class], version = 1, exportSchema = false)
abstract class AntiBurnoutDatabase : RoomDatabase() {

    abstract fun checkInDao(): CheckInDao

    companion object {
        @Volatile
        private var Instance: AntiBurnoutDatabase? = null

        fun getDatabase(context: Context): AntiBurnoutDatabase {
            // Open the database only once, and hand back that same one every time after
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, AntiBurnoutDatabase::class.java, "antiburnout_database")
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
