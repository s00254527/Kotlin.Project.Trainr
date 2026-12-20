package com.example.kotlinproject.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow



@Dao//this is the models and the interface for each of the crud operations
//this is for the exercises, workouts and sets.
interface ExerciseDao {
    @Insert suspend fun insert(exercise: Exercise): Long
    @Update suspend fun update(exercise: Exercise)
    @Delete suspend fun delete(exercise: Exercise)
    //this also includes queries based on your worksheets.
    @Query("SELECT * FROM exercises ORDER BY name") fun getAll(): Flow<List<Exercise>>
    //adding this for the photo path to retrieve them
    @Query("SELECT photoPath FROM exercises WHERE photoPath IS NOT NULL")
    suspend fun allPhotoPaths(): List<String>// Flow = UI updates automatically
    @Query("SELECT * FROM exercises WHERE id = :id") fun getById(id: Long): Flow<Exercise?>
    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun count(): Int
}
//this is the workouts
@Dao
interface WorkoutDao {
    @Insert suspend fun insert(workout: Workout): Long
    @Update suspend fun update(workout: Workout)
    @Delete suspend fun delete(workout: Workout)
    //these are used to get a list for the workouts screen
    @Query("SELECT * FROM workouts ORDER BY dateMillis DESC")
    fun getAll(): Flow<List<Workout>>
    //this is to get a specific workout
    @Transaction
    @Query("SELECT * FROM workouts WHERE id = :id")
    fun getWithSets(id: Long): Flow<WorkoutWithSets?>
    //this is to get the last workout date
    @Query("SELECT MAX(dateMillis) FROM workouts")
    suspend fun lastWorkoutDate(): Long?
}
//these are all of the enteries of tthe sets for the exercises
@Dao
interface SetEntryDao {
    @Insert suspend fun insert(set: SetEntry): Long
    @Update suspend fun update(set: SetEntry)
    @Delete suspend fun delete(set: SetEntry)
    //getting the sets in decending order of datetime
    @Query("SELECT * FROM set_entries WHERE exerciseId = :exerciseId ORDER BY timestamp DESC")
    fun getForExercise(exerciseId: Long): Flow<List<SetEntry>>
}