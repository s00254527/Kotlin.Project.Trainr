package com.example.kotlinproject.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState



// One tab in the bottom bar
data class BottomTab(val route: String, val label: String, val icon: ImageVector)
//this is a list of the tabs
val bottomTabs = listOf(
    BottomTab(Routes.HISTORY, "History", Icons.Default.DateRange),
    BottomTab(Routes.LIVE_SET, "Workout", Icons.Default.PlayArrow),
    BottomTab(Routes.EXERCISES, "Exercises", Icons.AutoMirrored.Filled.List),
    BottomTab(Routes.SETTINGS, "Settings", Icons.Default.Settings)
)
//so im adding in the shared navigation no dup copies on the back stack, tab state will be restored
fun navigateToTab(navController: NavHostController, route:String){
    navController.navigate(route){
        popUpTo(navController.graph.findStartDestination().id){
            saveState = true}
        launchSingleTop = true
        restoreState = true
    }
}


//this function is for the bottom navbar.
@Composable
fun TrainRBottomBar(navController: NavHostController) {
    // Which screen is showing now, so the right tab is highlighted
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    NavigationBar {
        bottomTabs.forEach { tab ->
            NavigationBarItem(
                selected = currentRoute == tab.route,
                onClick = {
                    navController.navigate(tab.route) {
                        // Don't pile up copies of tabs on the back stack
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(tab.label) }
            )
        }
    }
}

//This sis for landscape rail down the left side, so it keeps contents height
@Composable
fun TrainRNavRail(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    NavigationRail {
        bottomTabs.forEach { tab ->
            NavigationRailItem(
                selected = currentRoute == tab.route,
                onClick = { navigateToTab(navController, tab.route) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(tab.label) }
            )
        }
    }
}