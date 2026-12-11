package com.example.travelmate.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.travelmate.R
import java.util.concurrent.TimeUnit

// Notification worker
class TravelReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {

        // Read notification data
        val title = inputData.getString(KEY_TITLE)
            ?: "TravelMate Reminder"

        val message = inputData.getString(KEY_MESSAGE)
            ?: "You have an upcoming travel reminder."

        val notificationId = inputData.getInt(
            KEY_NOTIFICATION_ID,
            id.hashCode()
        )

        val uniqueWorkName = inputData.getString(
            KEY_UNIQUE_WORK_NAME
        )

        val shouldRepeat = inputData.getBoolean(
            KEY_REPEAT,
            false
        )

        return try {

            // Create notification channel
            createNotificationChannel()

            // Check permission
            val hasPermission =
                Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                        applicationContext.checkSelfPermission(
                            android.Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED

            if (!hasPermission) {
                return Result.success()
            }

            // Build notification
            val notification = NotificationCompat.Builder(
                applicationContext,
                CHANNEL_ID
            )
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText(message)
                )
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()

            // Show notification
            NotificationManagerCompat
                .from(applicationContext)
                .notify(notificationId, notification)

            // Repeat demo notifications
            if (shouldRepeat && !uniqueWorkName.isNullOrBlank()) {

                // Prepare next data
                val nextData = workDataOf(
                    KEY_TITLE to title,
                    KEY_MESSAGE to message,
                    KEY_NOTIFICATION_ID to notificationId,
                    KEY_UNIQUE_WORK_NAME to uniqueWorkName,
                    KEY_REPEAT to true
                )

                // Create next request
                val nextRequest =
                    OneTimeWorkRequestBuilder<TravelReminderWorker>()
                        .setInitialDelay(
                            NotificationScheduler.TEST_INTERVAL_MINUTES,
                            TimeUnit.MINUTES
                        )
                        .setInputData(nextData)
                        .build()

                // Schedule next reminder
                WorkManager.getInstance(applicationContext)
                    .enqueueUniqueWork(
                        uniqueWorkName,
                        ExistingWorkPolicy.APPEND_OR_REPLACE,
                        nextRequest
                    )
            }
            Result.success()
        } catch (exception: SecurityException) {
            // Handle permission errors
            Result.failure()
        } catch (exception: Exception) {
            // Retry failed work
            Result.retry()
        }
    }

    // Create notification channel
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "TravelMate Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description =
                    "Reminders for upcoming trips and activities"
            }

            // Get notification manager
            val manager = applicationContext.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    // Notification constants
    companion object {
        const val CHANNEL_ID = "travelmate_reminders"
        const val KEY_TITLE = "notification_title"
        const val KEY_MESSAGE = "notification_message"
        const val KEY_NOTIFICATION_ID = "notification_id"
        const val KEY_UNIQUE_WORK_NAME = "unique_work_name"
        const val KEY_REPEAT = "repeat_notification"
    }
}