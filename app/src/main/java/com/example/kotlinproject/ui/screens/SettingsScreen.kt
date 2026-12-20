package com.example.kotlinproject.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kotlinproject.ui.AppViewModelProvider
import com.example.kotlinproject.ui.viewmodel.SettingsViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> viewModel.onReminderToggle(granted) }

    fun onSwitchChanged(wantOn: Boolean) {
        val needsPermission = wantOn &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
        if (needsPermission) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        else viewModel.onReminderToggle(wantOn)
    }

    Scaffold(modifier = modifier, topBar = { TopAppBar(title = { Text("Settings") }) }) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize()
                .verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ---- Appearance (theme choice) ----
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Appearance", style = MaterialTheme.typography.titleMedium)
                        val options = listOf("system" to "System", "light" to "Light", "dark" to "Dark")
                        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                            options.forEachIndexed { index, (value, label) ->
                                SegmentedButton(
                                    selected = state.themeMode == value,
                                    onClick = { viewModel.onThemeChange(value) },
                                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size)
                                ) { Text(label) }
                            }
                        }
                    }
                }

                // ---- Rest-day reminder ----
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Rest-day reminder", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Checks once a day and notifies you if you haven't trained for a while.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = state.reminderEnabled, onCheckedChange = { onSwitchChanged(it) })
                        }
                        Text("Remind me after ${state.reminderDays} day(s) without a workout")
                        Slider(
                            value = state.reminderDays.toFloat(),
                            onValueChange = { viewModel.onDaysChange(it.roundToInt()) },
                            valueRange = 1f..7f,
                            steps = 5,
                            enabled = state.reminderEnabled
                        )
                        OutlinedButton(onClick = { viewModel.testReminderNow() }, enabled = state.reminderEnabled) {
                            Text("Send test notification now")
                        }
                    }
                }

                // ---- Photo clean-up ----
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Photo clean-up", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Runs weekly in the background and deletes photos no exercise uses any more.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ) //this is for the clean up
                        FilledTonalButton(onClick = { viewModel.runCleanupNow() }) { Text("Run clean-up now") }
                        state.cleanupMessage?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
                    }
                }
            }
        }
    }
}

