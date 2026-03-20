package com.codetracker

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.*
import com.codetracker.workers.DailyReminderWorker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class CodeTrackerApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        scheduleDailyReminders()
    }

    private fun createNotificationChannels() {
        val nm = getSystemService(NotificationManager::class.java)

        val reminderChannel = NotificationChannel(
            CHANNEL_REMINDER, "Daily Challenges", NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Hourly reminders to complete today's coding challenge"
            enableVibration(true)
        }

        val streakChannel = NotificationChannel(
            CHANNEL_STREAK, "Streak Updates", NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Notifications about your streak milestones"
        }

        nm.createNotificationChannels(listOf(reminderChannel, streakChannel))
    }

    private fun scheduleDailyReminders() {
        val workManager = WorkManager.getInstance(this)
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val reminderWork = PeriodicWorkRequestBuilder<DailyReminderWorker>(1, TimeUnit.HOURS)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.LINEAR, 15, TimeUnit.MINUTES)
            .build()

        workManager.enqueueUniquePeriodicWork(
            "daily_reminder",
            ExistingPeriodicWorkPolicy.KEEP,
            reminderWork
        )
    }

    companion object {
        const val CHANNEL_REMINDER = "channel_reminder"
        const val CHANNEL_STREAK   = "channel_streak"
    }
}
