package com.example.kotlinproject.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.kotlinproject.TrainRApplication
import java.util.concurrent.TimeUnit

class RestDayReminderWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as TrainRApplication
        return try {
            val force = inputData.getBoolean(KEY_FORCE, false)
            val limit = app.settings.reminderDays.value
            val last = app.repository.lastWorkoutDate()
            val daysSince = if (last == null) -1
            else TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - last).toInt()

            if (force || last == null || daysSince >= limit) {
                TrainRNotifications.showRestReminder(applicationContext, daysSince)
            }
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    companion object { const val KEY_FORCE = "force_show" }
}

