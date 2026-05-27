package com.example.weatherapplication.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.weatherapplication.App
import com.example.weatherapplication.notification.AppForegroundTracker
import com.example.weatherapplication.notification.HourlyWeatherNotificationScheduler
import com.example.weatherapplication.notification.WeatherNotificationPublisher
import kotlinx.coroutines.CancellationException

class HourlyWeatherNotificationWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            if (AppForegroundTracker.isAppInForeground(applicationContext)) {
                Result.success()
            } else {
                val application = applicationContext as App
                val favoriteCity = application.appContainer.weatherRepository
                    .getFavoriteCityForNotification()

                if (favoriteCity != null) {
                    WeatherNotificationPublisher.showFavoriteCityWeather(
                        context = applicationContext,
                        cityWeather = favoriteCity,
                    )
                }
                Result.success()
            }
        } catch (error: Exception) {
            if (error is CancellationException) {
                throw error
            }
            Result.success()
        } finally {
            HourlyWeatherNotificationScheduler.schedule(applicationContext)
        }
    }
}
