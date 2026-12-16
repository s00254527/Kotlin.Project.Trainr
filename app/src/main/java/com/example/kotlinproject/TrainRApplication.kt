package com.example.kotlinproject

import android.app.Application
import com.example.kotlinproject.data.TrainRDatabase
import com.example.kotlinproject.data.TrainRRepository

class TrainRApplication : Application() {
    // Using by lazy so the database and the repository are only created when they're needed
    val database by lazy { TrainRDatabase.getInstance(this) }
    val repository by lazy { TrainRRepository(database) }
}
