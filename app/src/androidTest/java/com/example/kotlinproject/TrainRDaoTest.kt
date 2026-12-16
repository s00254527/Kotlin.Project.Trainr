package com.example.kotlinproject

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kotlinproject.data.Exercise
import com.example.kotlinproject.data.SetEntry
import com.example.kotlinproject.data.TrainRDatabase
import com.example.kotlinproject.data.Workout
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TrainRDaoTest {
    private lateinit var db: TrainRDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, TrainRDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDb() = db.close()

    @Test
    fun insertExercise_thenReadItBack() = runTest {
        val id = db.exerciseDao().insert(Exercise(name = "Squat", muscleGroup = "Legs"))
        val saved = db.exerciseDao().getById(id).first()
        assertEquals("Squat", saved?.name)
    }

    @Test
    fun updateExercise_changesName() = runTest {
        val id = db.exerciseDao().insert(Exercise(name = "Squat", muscleGroup = "Legs"))
        val saved = db.exerciseDao().getById(id).first()!!
        db.exerciseDao().update(saved.copy(name = "Front squat"))
        assertEquals("Front squat", db.exerciseDao().getById(id).first()?.name)
    }

    @Test
    fun deleteExercise_removesIt() = runTest {
        val id = db.exerciseDao().insert(Exercise(name = "Squat", muscleGroup = "Legs"))
        db.exerciseDao().delete(db.exerciseDao().getById(id).first()!!)
        assertNull(db.exerciseDao().getById(id).first())
    }

    @Test
    fun deletingWorkout_cascadesToItsSets() = runTest {
        val exId = db.exerciseDao().insert(Exercise(name = "Bench", muscleGroup = "Chest"))
        val wId = db.workoutDao().insert(Workout(name = "Push day", dateMillis = 1_000L, notes = ""))
        db.setEntryDao().insert(SetEntry(workoutId = wId, exerciseId = exId, reps = 8, weightKg = 60.0, timestamp = 1_000L))
        db.setEntryDao().insert(SetEntry(workoutId = wId, exerciseId = exId, reps = 6, weightKg = 65.0, timestamp = 2_000L))

        val workout = db.workoutDao().getWithSets(wId).first()!!
        assertEquals(2, workout.sets.size)

        db.workoutDao().delete(workout.workout)
        assertTrue(db.setEntryDao().getForExercise(exId).first().isEmpty())
    }

    @Test
    fun lastWorkoutDate_returnsNewest() = runTest {
        db.workoutDao().insert(Workout(name = "Old", dateMillis = 1_000L, notes = ""))
        db.workoutDao().insert(Workout(name = "New", dateMillis = 5_000L, notes = ""))
        assertEquals(5_000L, db.workoutDao().lastWorkoutDate())
    }

    @Test
    fun allPhotoPaths_skipsExercisesWithoutPhotos() = runTest {
        db.exerciseDao().insert(Exercise(name = "A", muscleGroup = "Legs", photoPath = "/photos/a.jpg"))
        db.exerciseDao().insert(Exercise(name = "B", muscleGroup = "Legs"))
        assertEquals(listOf("/photos/a.jpg"), db.exerciseDao().allPhotoPaths())
    }
}