package com.example.kotlinproject.navigation

// Every destination in the app. {braces} are arguments; only IDs are passed.
object Routes {
    // Bottom bar tabs
    const val HISTORY = "history"          // start destination
    const val LIVE_SET = "live_set"
    const val EXERCISES = "exercises"
    const val SETTINGS = "settings"

    // Other screens
    const val WORKOUT_DETAIL = "workout_detail/{workoutId}"
    const val WORKOUT_EDIT = "workout_edit?workoutId={workoutId}"   // -1 = new
    const val EXERCISE_DETAIL = "exercise_detail/{exerciseId}"
    const val EXERCISE_EDIT = "exercise_edit?exerciseId={exerciseId}" // -1 = new
    const val CAMERA = "camera/{exerciseId}"

    // Helpers that build a route with a real ID filled in
    fun workoutDetail(id: Long) = "workout_detail/$id"
    fun workoutEdit(id: Long = -1L) = "workout_edit?workoutId=$id"
    fun exerciseDetail(id: Long) = "exercise_detail/$id"
    fun exerciseEdit(id: Long = -1L) = "exercise_edit?exerciseId=$id"
    fun camera(exerciseId: Long) = "camera/$exerciseId"
}
