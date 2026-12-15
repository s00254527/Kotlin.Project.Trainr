package com.example.kotlinproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.kotlinproject.navigation.TrainRBottomBar
import com.example.kotlinproject.navigation.TrainRNavHost
import com.example.kotlinproject.navigation.bottomTabs
import com.example.kotlinproject.ui.theme.KotlinProjectTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch { (application as TrainRApplication).repository.seedIfEmpty() }
        setContent {
            KotlinProjectTheme {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                // Only show the bottom bar on the four tab screens
                val showBottomBar = backStackEntry?.destination?.route in bottomTabs.map { it.route }

                Scaffold(
                    bottomBar = { if (showBottomBar) TrainRBottomBar(navController) }
                ) { innerPadding ->
                    TrainRNavHost(
                        navController = navController,
                        modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    KotlinProjectTheme {
        Greeting("Android")
    }
}

@Composable
fun TrainRTheme(
    darkTheme:Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {

}
