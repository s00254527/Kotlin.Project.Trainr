package com.example.kotlinproject.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.kotlinproject.ui.screens.ExerciseDetailScreen
import com.example.kotlinproject.ui.screens.ExerciseEditScreen
import com.example.kotlinproject.ui.screens.ExerciseListScreen
import com.example.kotlinproject.ui.screens.NavAction
import com.example.kotlinproject.ui.screens.PlaceholderScreen

@Composable
fun TrainRNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(navController = navController, startDestination = Routes.HISTORY, modifier = modifier) {

        // ---- Tabs ----
        composable(Routes.HISTORY) {
            PlaceholderScreen("Workout history", actions = listOf(
                NavAction("Open workout 1") { navController.navigate(Routes.workoutDetail(1)) },
                NavAction("+ New workout") { navController.navigate(Routes.workoutEdit()) }
            ))
        }
        composable(Routes.LIVE_SET) {
            PlaceholderScreen("Live set", actions = listOf(
                NavAction("Finish workout") { navController.navigate(Routes.workoutDetail(1)) }
            ))
        }
        composable(Routes.EXERCISES) {
            ExerciseListScreen(
                onOpen = { id -> navController.navigate(Routes.exerciseDetail(id)) },
                onAdd = { navController.navigate(Routes.exerciseEdit()) }
            )
        }
        composable(Routes.SETTINGS) { PlaceholderScreen("Settings") }

        // ---- Workout screens ----
        composable(
            Routes.WORKOUT_DETAIL,
            arguments = listOf(navArgument("workoutId") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("workoutId") ?: -1L
            PlaceholderScreen("Workout #$id", onBack = { navController.popBackStack() }, actions = listOf(
                NavAction("Edit workout") { navController.navigate(Routes.workoutEdit(id)) }
            ))
        }
        composable(
            Routes.WORKOUT_EDIT,
            arguments = listOf(navArgument("workoutId") { type = NavType.LongType; defaultValue = -1L })
        ) { entry ->
            val id = entry.arguments?.getLong("workoutId") ?: -1L
            PlaceholderScreen(if (id == -1L) "New workout" else "Edit workout #$id",
                onBack = { navController.popBackStack() }, actions = listOf(
                    NavAction("Save and start") {
                        navController.navigate(Routes.LIVE_SET) { popUpTo(Routes.HISTORY) }
                    },
                    NavAction("Cancel") { navController.popBackStack() }
                ))
        }

        // ---- Exercise screens ----
        composable(
            Routes.EXERCISE_DETAIL,
            arguments = listOf(navArgument("exerciseId") { type = NavType.LongType })
        ) {
            ExerciseDetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate(Routes.exerciseEdit(id)) }
            )
        }
        composable(
            Routes.EXERCISE_EDIT,
            arguments = listOf(navArgument("exerciseId") { type = NavType.LongType; defaultValue = -1L })
        ) { entry ->
            val id = entry.arguments?.getLong("exerciseId") ?: -1L
            ExerciseEditScreen(
                onDone = { navController.popBackStack() },
                onAddPhoto = { navController.navigate(Routes.camera(id)) }
            )
        }
        composable(
            Routes.CAMERA,
            arguments = listOf(navArgument("exerciseId") { type = NavType.LongType })
        ) {
            PlaceholderScreen("Camera", onBack = { navController.popBackStack() }, actions = listOf(
                NavAction("Use photo") { navController.popBackStack() }
            ))
        }
    }
}