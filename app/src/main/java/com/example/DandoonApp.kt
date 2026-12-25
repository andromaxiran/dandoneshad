package com.example

import android.app.Application
import android.content.Context
import com.example.audio.AudioFeedbackEngine
import com.example.data.local.DandoonDatabase
import com.example.data.preferences.PreferencesRepository
import com.example.data.repository.DentalProgressRepository

class AppContainer(context: Context) {
    private val database = DandoonDatabase.getInstance(context)
    val progressRepository = DentalProgressRepository(database.dentalDao())
    val preferencesRepository = PreferencesRepository(context)
    val audioEngine = AudioFeedbackEngine(context)
}

class DandoonApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun onTerminate() {
        super.onTerminate()
        container.audioEngine.release()
    }
}
