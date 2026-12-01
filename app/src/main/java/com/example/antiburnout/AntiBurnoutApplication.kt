package com.example.antiburnout

import android.app.Application
import com.example.antiburnout.data.AppContainer
import com.example.antiburnout.data.DefaultAppContainer

class AntiBurnoutApplication : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
