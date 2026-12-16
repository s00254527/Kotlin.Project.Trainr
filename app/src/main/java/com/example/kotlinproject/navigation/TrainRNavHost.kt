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
import com.example.kotlinproject.ui.screens.HistoryScreen
import com.example.kotlinproject.ui.screens.WorkoutDetailScreen
import com.example.kotlinproject.ui.screens.WorkoutEditScreen

//this is for camrea screens
import com.example.kotlinproject.ui.screens.CameraScreen
import com.example.kotlinproject.ui.screens.LiveSetScreen
import com.example.kotlinproject.ui.screens.SettingsScreen

@Composable
fun TrainRNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(navController = navController, startDestination = Routes.HISTORY, modifier = modifier) {

        // ---- Tabs ----
        composable(Routes.HISTORY) {
            HistoryScreen(
                onOpen = { id -> navController.navigate(Routes.workoutDetail(id)) },
                onAdd = { navController.navigate(Routes.workoutEdit()) }
            )
        }
        composable(Routes.LIVE_SET) {
            LiveSetScreen(
                onStartWorkout = { navController.navigate(Routes.workoutEdit()) },
                onFinish = { id -> navController.navigate(Routes.workoutDetail(id)) }
            )
        }

        composable(Routes.EXERCISES) {
            ExerciseListScreen(
                onOpen = { id -> navController.navigate(Routes.exerciseDetail(id)) },
                onAdd = { navController.navigate(Routes.exerciseEdit()) }
            )
        }
        //updated this for the settings screen
        composable(Routes.SETTINGS) { SettingsScreen() }

        // ---- Workout screens ----
        composable(
            Routes.WORKOUT_DETAIL,
            arguments = listOf(navArgument("workoutId") { type = NavType.LongType })
        ) {
            WorkoutDetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate(Routes.workoutEdit(id)) }
            )
        }
        composable(
            Routes.WORKOUT_EDIT,
            arguments = listOf(navArgument("workoutId") { type = NavType.LongType; defaultValue = -1L })
        ) { entry ->
            val isNew = (entry.arguments?.getLong("workoutId") ?: -1L) == -1L
            WorkoutEditScreen(
                onCancel = { navController.popBackStack() },
                onSaved = { savedId ->
                    if (isNew) {
                        navigateToTab(navController, Routes.LIVE_SET)//this is for the live set
                        // New workout: open it, and make Back return to History (not the form)
                        navController.navigate(Routes.workoutDetail(savedId)) { popUpTo(Routes.HISTORY) }
                    } else {
                        navController.popBackStack()
                    }
                }
            )
        }

        // ---- Exercise screens ----
        composable(
            Routes.EXERCISE_DETAIL,
            arguments = listOf(navArgument("exerciseId") { type = NavType.LongType })
        ) {
            ExerciseDetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate(Routes.exerciseEdit(id)) },
                onTakePhoto ={id -> navController.navigate(Routes.camera(id))}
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
            CameraScreen(onBack = { navController.popBackStack() })
        }
    }
}