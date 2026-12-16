package com.example.kotlinproject.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.kotlinproject.TrainRApplication
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit

class PhotoCleanupWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val app = applicationContext as TrainRApplication
            val used = app.repository.usedPhotoPaths().toSet()
            val minAge = inputData.getLong(KEY_MIN_AGE_MS, TimeUnit.HOURS.toMillis(1))
            val now = System.currentTimeMillis()
            var deleted = 0

            File(applicationContext.filesDir, "photos").listFiles()?.forEach { file ->
                val orphan = file.absolutePath !in used
                val oldEnough = now - file.lastModified() >= minAge
                if (orphan && oldEnough && file.delete()) deleted++
            }
            Result.success(workDataOf(KEY_DELETED to deleted))
        } catch (e: Exception) {
            Result.failure()
        }
    }

    companion object {
        const val KEY_DELETED = "deleted_count"
        const val KEY_MIN_AGE_MS = "min_age_ms"
    }
}

