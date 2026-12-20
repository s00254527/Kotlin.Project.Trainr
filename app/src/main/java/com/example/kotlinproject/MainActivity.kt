package com.example.kotlinproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.kotlinproject.navigation.TrainRBottomBar
import com.example.kotlinproject.navigation.TrainRNavHost
import com.example.kotlinproject.navigation.TrainRNavRail
import com.example.kotlinproject.navigation.bottomTabs
import com.example.kotlinproject.ui.isLandscape
import com.example.kotlinproject.ui.theme.KotlinProjectTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch { (application as TrainRApplication).repository.seedIfEmpty() }

        setContent {
            // ---- Theme choice from Settings (System / Light / Dark) ----
            val settings = (application as TrainRApplication).settings
            val themeMode by settings.themeMode.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                "light" -> false
                "dark" -> true
                else -> isSystemInDarkTheme()
            }

            // Status bar / nav bar icons follow the chosen theme
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT
                    ) { darkTheme },
                    //copy and pasted from above
                    navigationBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT
                    ) { darkTheme }
                )
                onDispose { }
            }
        //this is getting kotlines theme and the dark theme
            KotlinProjectTheme(darkTheme = darkTheme) {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val onTabScreen = backStackEntry?.destination?.route in bottomTabs.map { it.route }
                val landscape = isLandscape()

                Scaffold(
                    // Bottom bar only in portrait, and only on the 4 tab screens
                    bottomBar = { if (onTabScreen && !landscape) TrainRBottomBar(navController) }
                ) { innerPadding ->
                    Row(Modifier.padding(bottom = innerPadding.calculateBottomPadding())) {
                        // Rail only in landscape
                        if (onTabScreen && landscape) TrainRNavRail(navController)
                        TrainRNavHost(navController = navController, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}