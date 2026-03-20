package com.codetracker.workers

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.codetracker.CodeTrackerApp
import com.codetracker.MainActivity
import com.codetracker.data.repository.TrackerRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.Calendar

@HiltWorker
class DailyReminderWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: TrackerRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val settings = repository.userSettings.first()

        if (!settings.notificationsEnabled) return Result.success()

        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        if (hour < settings.notifyHourStart || hour > settings.notifyHourEnd) return Result.success()

        var lcDone = true
        var cfDone = true
        var lcStreak = 0
        var cfStreak = 0

        if (settings.leetcodeUsername.isNotBlank()) {
            repository.fetchLeetCodeStats(settings.leetcodeUsername).onSuccess { stats ->
                lcDone = stats.todayCompleted
                lcStreak = stats.streak
            }
        }

        if (settings.codeforcesHandle.isNotBlank()) {
            repository.fetchCodeforcesStats(settings.codeforcesHandle).onSuccess { stats ->
                cfDone = stats.todayCompleted
                cfStreak = stats.streak
            }
        }

        val allDone = lcDone && cfDone
        if (allDone) {
            // Update widgets and skip notification
            updateWidgets()
            return Result.success()
        }

        // Build notification
        val pendingPlatforms = buildList {
            if (!lcDone && settings.leetcodeUsername.isNotBlank()) add("LeetCode")
            if (!cfDone && settings.codeforcesHandle.isNotBlank()) add("Codeforces")
        }

        val title = when {
            pendingPlatforms.size == 2 -> "⚡ Complete today's challenges!"
            pendingPlatforms.first() == "LeetCode" -> "🧩 LeetCode daily not done yet!"
            else -> "⚡ Codeforces daily not done yet!"
        }

        val streakMsg = buildString {
            if (!lcDone && lcStreak > 0) append("LC Streak: $lcStreak days at risk. ")
            if (!cfDone && cfStreak > 0) append("CF Streak: $cfStreak days at risk.")
        }

        val body = if (streakMsg.isNotBlank()) streakMsg
        else "Don't break your streak! Solve a problem on ${pendingPlatforms.joinToString(" & ")} now."

        sendNotification(title, body)
        updateWidgets()

        return Result.success()
    }

    private fun sendNotification(title: String, body: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        try {
            val notification = NotificationCompat.Builder(context, CodeTrackerApp.CHANNEL_REMINDER)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setVibrate(longArrayOf(0, 300, 100, 300))
                .build()

            NotificationManagerCompat.from(context).notify(NOTIF_ID, notification)
        } catch (e: SecurityException) {
            // Permission not granted
        }
    }

    private fun updateWidgets() {
        // Trigger widget updates
        val intent = Intent("android.appwidget.action.APPWIDGET_UPDATE")
        context.sendBroadcast(intent)
    }

    companion object {
        const val NOTIF_ID = 1001
    }
}
