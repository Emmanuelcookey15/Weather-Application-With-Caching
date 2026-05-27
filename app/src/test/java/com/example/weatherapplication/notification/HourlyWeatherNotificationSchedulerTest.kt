package com.example.weatherapplication.notification

import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class HourlyWeatherNotificationSchedulerTest {
    @Test
    fun delayIsCalculatedUntilTheNextTopOfTheHour() {
        val clock = Clock.fixed(
            Instant.parse("2026-05-26T13:24:10Z"),
            ZoneOffset.UTC,
        )

        val delay = HourlyWeatherNotificationScheduler.delayUntilNextHourMillis(clock)

        assertEquals(2_150_000L, delay)
    }

    @Test
    fun exactHourSchedulesTheNextHourInsteadOfImmediately() {
        val clock = Clock.fixed(
            Instant.parse("2026-05-26T14:00:00Z"),
            ZoneOffset.UTC,
        )

        val delay = HourlyWeatherNotificationScheduler.delayUntilNextHourMillis(clock)

        assertEquals(3_600_000L, delay)
    }
}
