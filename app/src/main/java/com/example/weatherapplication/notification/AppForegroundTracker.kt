package com.example.weatherapplication.notification

import android.app.Application
import android.content.Context
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner

object AppForegroundTracker : DefaultLifecycleObserver {
    private const val PREFERENCES_NAME = "weather_application_state"
    private const val FOREGROUND_KEY = "foreground"

    private lateinit var application: Application

    fun register(application: Application) {
        this.application = application
        writeForegroundState(false)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    fun isAppInForeground(context: Context): Boolean {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .getBoolean(FOREGROUND_KEY, false)
    }

    override fun onStart(owner: LifecycleOwner) {
        writeForegroundState(true)
    }

    override fun onStop(owner: LifecycleOwner) {
        writeForegroundState(false)
    }

    private fun writeForegroundState(isForeground: Boolean) {
        if (!::application.isInitialized) return
        application.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(FOREGROUND_KEY, isForeground)
            .apply()
    }
}
