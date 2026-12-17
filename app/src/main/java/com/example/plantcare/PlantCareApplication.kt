package com.example.plantcare

import android.app.Application
import com.example.plantcare.data.AppContainer

class PlantCareApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        AppContainer.initialize(this)
    }
}