package com.example.kotlinproject.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
//this is used to dricribe each of the tables.
//the base information is thrown in here.
@Entity(tableName = "Exercises")
data class Exercise(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name:String,
    val muscleGroup:String,
    val equipment: String ="Barbell",
    val targetSets:Int = 3,
    val targetReps:Int = 10,
    val photoPath: String? = null
//camrea x photo to be added in the future
)
//this is for the gym session
@Entity(tableName = "Workouts")
data class Workout(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name:String,
    val dateMillis:Long = System.currentTimeMillis(),
    val notes: String =""

)

//this is going to be linking a workout to an exercise
// Table one set, linking a workout to an exercise.
// CASCADE = deleting a workout or exercise also deletes its sets. -
//would cause refferential integrity issues.
@Entity(
    tableName = "set_entries",
    foreignKeys = [
        ForeignKey(entity = Workout::class, parentColumns = ["id"],
            childColumns = ["workoutId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Exercise::class, parentColumns = ["id"],
            childColumns = ["exerciseId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("workoutId"), Index("exerciseId")]
)
//this is an entry of the set.
data class SetEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutId: Long,
    val exerciseId: Long,
    val reps: Int,
    val weightKg: Double,
    val timestamp: Long = System.currentTimeMillis()
)

//not a table: a workout loaded together with all its sets
data class WorkoutWithSets(
    @Embedded val workout: Workout,
    @Relation(parentColumn = "id", entityColumn = "workoutId")
    val sets: List<SetEntry>
)
