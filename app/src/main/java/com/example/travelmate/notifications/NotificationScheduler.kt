package com.example.travelmate.notifications

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.travelmate.data.model.Activity
import com.example.travelmate.data.model.Trip
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

// Notification Scheduler
object NotificationScheduler {

    // Demo settings
    const val DEMO_MODE = true
    const val TEST_INTERVAL_MINUTES = 1L

    // Date formats
    private const val DATE_FORMAT = "yyyy-MM-dd"
    private const val DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm"

    // Trip reminders
    fun scheduleTripReminder(
        context: Context,
        trip: Trip
    ) {
        val startDate = parseDate(trip.startDate) ?: run {
            cancelTripReminder(context, trip.tripId)
            return
        }

        // Check trip date
        if (!isTodayOrFuture(startDate)) {
            cancelTripReminder(context, trip.tripId)
            return
        }

        val reminderCalendar = Calendar.getInstance().apply {
            time = startDate
            add(Calendar.DAY_OF_YEAR, -1)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val reminderTime = reminderCalendar.time

        // Check reminder time
        if (!DEMO_MODE && reminderTime.time <= System.currentTimeMillis()) {
            cancelTripReminder(context, trip.tripId)
            return
        }

        // Schedule reminder
        scheduleReminder(
            context = context,
            uniqueName = "trip_${trip.tripId}",
            title = "Upcoming Trip",
            message = if (DEMO_MODE) {
                "Your trip to ${trip.destination} is scheduled to start on ${trip.startDate}."
            } else {
                "Your trip to ${trip.destination} starts tomorrow."
            },
            reminderTime = reminderTime
        )
    }

    // Activity reminders
    fun scheduleActivityReminder(
        context: Context,
        activity: Activity,
        tripName: String
    ) {
        val activityDateTime = parseDateTime(
            activity.activityDate,
            activity.startTime
        ) ?: run {
            cancelActivityReminder(context, activity.activityId)
            return
        }

        // Check activity time
        if (activityDateTime.time <= System.currentTimeMillis()) {
            cancelActivityReminder(context, activity.activityId)
            return
        }

        // Calculate reminder time
        val reminderTime = Date(
            activityDateTime.time -
                    TimeUnit.MINUTES.toMillis(30)
        )

        // Check reminder time
        if (!DEMO_MODE && reminderTime.time <= System.currentTimeMillis()) {
            cancelActivityReminder(context, activity.activityId)
            return
        }

        // Schedule reminder
        scheduleReminder(
            context = context,
            uniqueName = "activity_${activity.activityId}",
            title = "Upcoming Travel Activity",
            message = if (DEMO_MODE) {
                "${activity.activityName} for $tripName is scheduled on ${activity.activityDate} at ${activity.startTime}."
            } else {
                "${activity.activityName} for $tripName starts in 30 minutes."
            },
            reminderTime = reminderTime
        )
    }

    // Cancel trip reminder
    fun cancelTripReminder(
        context: Context,
        tripId: Int
    ) {
        WorkManager.getInstance(context)
            .cancelUniqueWork("trip_$tripId")
    }

    // Cancel activity reminder
    fun cancelActivityReminder(
        context: Context,
        activityId: Int
    ) {
        WorkManager.getInstance(context)
            .cancelUniqueWork("activity_$activityId")
    }

    // Common scheduler
    private fun scheduleReminder(
        context: Context,
        uniqueName: String,
        title: String,
        message: String,
        reminderTime: Date
    ) {
        val currentTime = System.currentTimeMillis()

        // Calculate delay
        val delay = if (DEMO_MODE) {
            TimeUnit.MINUTES.toMillis(TEST_INTERVAL_MINUTES)
        } else {
            reminderTime.time - currentTime
        }

        // Validate delay
        if (delay <= 0) {
            WorkManager.getInstance(context)
                .cancelUniqueWork(uniqueName)
            return
        }

        // Notification data
        val data: Data = workDataOf(
            TravelReminderWorker.KEY_TITLE to title,
            TravelReminderWorker.KEY_MESSAGE to message,
            TravelReminderWorker.KEY_NOTIFICATION_ID to uniqueName.hashCode(),
            TravelReminderWorker.KEY_UNIQUE_WORK_NAME to uniqueName,
            TravelReminderWorker.KEY_REPEAT to DEMO_MODE
        )

        // Create work request
        val request =
            OneTimeWorkRequestBuilder<TravelReminderWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(data)
                .build()

        // Enqueue reminder
        WorkManager.getInstance(context).enqueueUniqueWork(
            uniqueName,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    // Date validation
    private fun isTodayOrFuture(date: Date): Boolean {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        return date.time >= today.timeInMillis
    }

    // Parse trip date
    private fun parseDate(value: String): Date? {
        return try {
            val formatter = SimpleDateFormat(
                DATE_FORMAT,
                Locale.US
            ).apply {
                isLenient = false
            }

            val input = value.trim()
            val position = ParsePosition(0)
            val parsedDate = formatter.parse(input, position)

            if (
                parsedDate != null &&
                position.index == input.length
            ) {
                parsedDate
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    // Parse activity time
    private fun parseDateTime(
        date: String,
        time: String
    ): Date? {
        return try {
            val formatter = SimpleDateFormat(
                DATE_TIME_FORMAT,
                Locale.US
            ).apply {
                isLenient = false
            }

            val input = "${date.trim()} ${time.trim()}"
            val position = ParsePosition(0)
            val parsedDateTime = formatter.parse(input, position)

            if (
                parsedDateTime != null &&
                position.index == input.length
            ) {
                parsedDateTime
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}