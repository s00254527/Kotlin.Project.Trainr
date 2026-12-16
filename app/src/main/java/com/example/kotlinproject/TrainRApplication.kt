package com.example.kotlinproject

import android.app.Application
import com.example.kotlinproject.data.TrainRDatabase
import com.example.kotlinproject.data.TrainRRepository
//these are for the settings
import com.example.kotlinproject.data.SettingsStore
import com.example.kotlinproject.work.TrainRNotifications
import com.example.kotlinproject.work.WorkScheduler
class TrainRApplication : Application() {
    // Using by lazy so the database and the repository are only created when they're needed
    val database by lazy { TrainRDatabase.getInstance(this) }
    val repository by lazy { TrainRRepository(database) }
    val settings by lazy { SettingsStore(this) }
//creatomg the trainer notifications
    override fun onCreate() {
        super.onCreate()
        TrainRNotifications.createChannel(this)
        WorkScheduler.scheduleCleanup(this)
        if (settings.reminderEnabled.value) WorkScheduler.scheduleReminder(this)
    }
}
