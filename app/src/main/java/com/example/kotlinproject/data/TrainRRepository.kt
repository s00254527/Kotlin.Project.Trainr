package com.example.kotlinproject.data

import kotlinx.coroutines.flow.Flow
import com.example.kotlinproject.data.Exercise
import com.example.kotlinproject.data.ExerciseDao
import com.example.kotlinproject.data.SetEntry
import com.example.kotlinproject.data.SetEntryDao
import com.example.kotlinproject.data.TrainRDatabase
import com.example.kotlinproject.data.Workout
import com.example.kotlinproject.data.WorkoutDao
import kotlinx.coroutines.flow.first
import java.io.File

//single entry point to the data,
//this is the datamodel for the database so the actual database doent get
//'touched' in a sense withought these functions
class TrainRRepository(db: TrainRDatabase) {
    private val exerciseDao = db.exerciseDao()
    private val workoutDao = db.workoutDao()
    private val setEntryDao = db.setEntryDao()

    // Exercises
    val exercises: Flow<List<Exercise>> = exerciseDao.getAll()
    fun exercise(id: Long) = exerciseDao.getById(id)
    suspend fun saveExercise(e: Exercise): Long =
        if (e.id == 0L) exerciseDao.insert(e) else { exerciseDao.update(e); e.id }
    suspend fun deleteExercise(e: Exercise) = exerciseDao.delete(e)

    // Attach a new photo to an exercise and delete the old photo file
    suspend fun setExercisePhoto(exerciseId: Long, path: String) {
        exerciseDao.getById(exerciseId).first()?.let { old ->//such a bitch to get working
            old.photoPath?.let { File(it).delete() }
            exerciseDao.update(old.copy(photoPath = path))
        }
    }
    //this suspeds teh phots to get them
    suspend fun usedPhotoPaths(): List<String> = exerciseDao.allPhotoPaths()

    // Workouts
    val workouts: Flow<List<Workout>> = workoutDao.getAll()
    fun workoutWithSets(id: Long) = workoutDao.getWithSets(id)
    suspend fun saveWorkout(w: Workout): Long =
        if (w.id == 0L) workoutDao.insert(w) else { workoutDao.update(w); w.id }
    suspend fun deleteWorkout(w: Workout) = workoutDao.delete(w)
    suspend fun lastWorkoutDate() = workoutDao.lastWorkoutDate()

    // Sets
    suspend fun addSet(s: SetEntry) = setEntryDao.insert(s)
    suspend fun updateSet(s: SetEntry) = setEntryDao.update(s)
    suspend fun deleteSet(s: SetEntry) = setEntryDao.delete(s)
    fun setsForExercise(exerciseId: Long) = setEntryDao.getForExercise(exerciseId)

    // Starter exercises on first launch so the library isn't empty
    suspend fun seedIfEmpty() {
        if (exerciseDao.count() == 0) {
            listOf(
                Exercise(name = "Bench press", muscleGroup = "Chest"),
                Exercise(name = "Squat", muscleGroup = "Legs"),
                Exercise(name = "Deadlift", muscleGroup = "Back"),
                Exercise(name = "Overhead press", muscleGroup = "Shoulders"),
                Exercise(name = "Barbell row", muscleGroup = "Back")
            ).forEach { exerciseDao.insert(it) }
        }
    }
}