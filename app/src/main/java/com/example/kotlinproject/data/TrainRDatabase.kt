package com.example.kotlinproject.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

//this is creating the objects for the database itself
@Database(
    entities = [Exercise::class, Workout::class, SetEntry::class],
    version = 1,//this created 1 version for the database
    exportSchema = false
)
//this is the database itself it inherites from ROOM
abstract class TrainRDatabase : RoomDatabase(){
    abstract fun exerciseDao(): ExerciseDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun setEntryDao(): SetEntryDao

    companion object {
        // Holds the one database object; this is the INSTANCE the code below uses
        @Volatile
        private var INSTANCE: TrainRDatabase? = null

        // Only ever one database object for the whole app
        fun getInstance(context: Context): TrainRDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TrainRDatabase::class.java,
                    "trainr.db"
                ).build().also { INSTANCE = it }
            }
    }
}