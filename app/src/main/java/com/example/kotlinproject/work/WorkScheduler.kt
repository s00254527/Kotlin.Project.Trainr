package com.example.kotlinproject.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.UUID
import java.util.concurrent.TimeUnit

object WorkScheduler {
    private const val REMINDER_WORK = "rest_day_reminder"
    private const val CLEANUP_WORK = "photo_cleanup"

    private val batteryOk = Constraints.Builder().setRequiresBatteryNotLow(true).build()

    fun scheduleReminder(context: Context) {
        val request = PeriodicWorkRequestBuilder<RestDayReminderWorker>(1, TimeUnit.DAYS)
            .setConstraints(batteryOk)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(REMINDER_WORK, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    fun cancelReminder(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(REMINDER_WORK)
    }

    fun scheduleCleanup(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .setRequiresStorageNotLow(true)
            .build()
        val request = PeriodicWorkRequestBuilder<PhotoCleanupWorker>(7, TimeUnit.DAYS)
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(CLEANUP_WORK, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    fun runReminderNow(context: Context) {
        val request = OneTimeWorkRequestBuilder<RestDayReminderWorker>()
            .setInputData(workDataOf(RestDayReminderWorker.KEY_FORCE to true))
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork("reminder_now", ExistingWorkPolicy.REPLACE, request)
    }

    fun runCleanupNow(context: Context): UUID {
        val request = OneTimeWorkRequestBuilder<PhotoCleanupWorker>()
            .setInputData(workDataOf(PhotoCleanupWorker.KEY_MIN_AGE_MS to 0L))
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork("cleanup_now", ExistingWorkPolicy.REPLACE, request)
        return request.id
    }
}