package com.example.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.R

/**
 * Educational Notification System:
 * Demonstrates local Android Notification Channels & NotificationManager.
 *
 * FCM Architecture Note:
 * For cloud-triggered notifications, a FirebaseMessagingService subclass handles
 * incoming messages from FCM servers when the app is in background or foreground.
 */
class NotificationHelper(private val context: Context) {

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    companion object {
        const val CHANNEL_ID = "bloom_garden_reminders"
        const val CHANNEL_NAME = "Bloom Task & Habit Reminders"
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Sends friendly reminders to water your plant and complete study tasks."
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun sendTaskReminderNotification(taskTitle: String) {
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setContentTitle("Bloom Reminder 🌸")
            .setContentText("Don't forget to complete: $taskTitle! Water your garden sprout 🌱")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        notificationManager.notify((System.currentTimeMillis() % 10000).toInt(), builder.build())
    }

    fun sendHabitReminderNotification(habitTitle: String) {
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setContentTitle("Habit Streak Check 🔥")
            .setContentText("Time for your habit: $habitTitle! Keep your streak blooming.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        notificationManager.notify((System.currentTimeMillis() % 10000).toInt(), builder.build())
    }
}
