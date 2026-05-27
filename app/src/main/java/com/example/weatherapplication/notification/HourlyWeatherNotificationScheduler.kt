package com.example.weatherapplication.notification

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.weatherapplication.worker.HourlyWeatherNotificationWorker
import java.time.Clock
import java.time.Duration
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit

object HourlyWeatherNotificationScheduler {
    private const val UNIQUE_WORK_NAME = "favorite-city-hourly-weather"

    fun schedule(
        context: Context,
        clock: Clock = Clock.systemDefaultZone(),
    ) {
        val workRequest = OneTimeWorkRequestBuilder<HourlyWeatherNotificationWorker>()
            .setInitialDelay(delayUntilNextHourMillis(clock), TimeUnit.MILLISECONDS)
            .addTag(UNIQUE_WORK_NAME)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            UNIQUE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            workRequest,
        )
    }

    fun delayUntilNextHourMillis(clock: Clock): Long {
        val now = ZonedDateTime.now(clock)
        val nextHour = now.truncatedTo(ChronoUnit.HOURS).plusHours(1)
        val delay = Duration.between(now, nextHour).toMillis()
        return delay.coerceAtLeast(0L)
    }
}
