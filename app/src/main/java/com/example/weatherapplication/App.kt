package com.example.weatherapplication

import android.app.Application
import com.example.weatherapplication.di.AppContainer
import com.example.weatherapplication.notification.AppForegroundTracker
import com.example.weatherapplication.notification.HourlyWeatherNotificationScheduler

class App : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
        appContainer.primeLocalCache()
        AppForegroundTracker.register(this)
        HourlyWeatherNotificationScheduler.schedule(this)
    }
}
