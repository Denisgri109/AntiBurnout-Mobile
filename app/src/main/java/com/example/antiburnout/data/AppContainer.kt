package com.example.antiburnout.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.example.antiburnout.network.AntiBurnoutApiService
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

interface AppContainer {
    val sessionsRepository: SessionsRepository
    val breaksRepository: BreaksRepository
    val checkInsRepository: CheckInsRepository
    val userPreferencesRepository: UserPreferencesRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    // Our mock desk data on GitHub. To use the real FastAPI server, change this address
    private val baseUrl =
        "https://raw.githubusercontent.com/Denisgri109/AntiBurnout-Mobile/main/mock-api/"

    private val json = Json { ignoreUnknownKeys = true }

    private val retrofit: Retrofit = Retrofit.Builder()
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .baseUrl(baseUrl)
        .build()

    private val retrofitService: AntiBurnoutApiService by lazy {
        retrofit.create(AntiBurnoutApiService::class.java)
    }

    override val sessionsRepository: SessionsRepository by lazy {
        NetworkSessionsRepository(retrofitService)
    }

    override val breaksRepository: BreaksRepository by lazy {
        NetworkBreaksRepository(retrofitService)
    }

    override val checkInsRepository: CheckInsRepository by lazy {
        OfflineCheckInsRepository(AntiBurnoutDatabase.getDatabase(context).checkInDao())
    }

    override val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context.dataStore)
    }
}
