package com.example.antiburnout.data

import com.example.antiburnout.network.AntiBurnoutApiService
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit

interface AppContainer {
    val sessionsRepository: SessionsRepository
    val breaksRepository: BreaksRepository
}

class DefaultAppContainer : AppContainer {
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
}
