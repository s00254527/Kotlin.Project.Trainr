package com.example.kotlinproject.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kotlinproject.ui.AppViewModelProvider
import com.example.kotlinproject.ui.isLandscape
import com.example.kotlinproject.ui.viewmodel.LiveSetUiState
import com.example.kotlinproject.ui.viewmodel.LiveSetViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveSetScreen(
    onStartWorkout: () -> Unit,
    onFinish: (Long) -> Unit,
    viewModel: LiveSetViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // ---- Android Sensor Framework ----
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val accelerometer = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    val gyroscope = remember { sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE) }

    // Listen only while this screen is visible and the app is in the foreground
    LifecycleResumeEffect(Unit) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val timeMs = event.timestamp / 1_000_000          // nanoseconds -> ms
                val (x, y, z) = Triple(event.values[0], event.values[1], event.values[2])
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> viewModel.onAccelerometer(x, y, z, timeMs)
                    Sensor.TYPE_GYROSCOPE -> viewModel.onGyroscope(x, y, z, timeMs)
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        accelerometer?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME) }
        gyroscope?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME) }

        onPauseOrDispose { sensorManager.unregisterListener(listener) }   // saves battery
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(title = {
                Column {
                    Text("Live set")
                    state.workout?.let { Text(it.name, style = MaterialTheme.typography.bodyMedium) }
                }
            })
        }
    ) { padding ->
        val workout = state.workout
        when {
            // Empty state: nothing to log into yet
            workout == null -> Column(
                Modifier.padding(padding).fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Start a workout first, then log sets here.", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(16.dp))
                Button(onClick = onStartWorkout) { Text("Start workout") }
            }

            // Landscape: counter on the left, controls on the right
            isLandscape() -> Row(
                Modifier.padding(padding).fillMaxSize().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RepCounterDisplay(state, accelerometer != null, gyroscope != null, Modifier.weight(1f))
                SetControls(
                    state, viewModel, onFinish = { onFinish(workout.id) },
                    Modifier.weight(1f).verticalScroll(rememberScrollState())
                )
            }

            // Portrait: counter above controls
            else -> Column(
                Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RepCounterDisplay(state, accelerometer != null, gyroscope != null, Modifier.fillMaxWidth())
                SetControls(state, viewModel, onFinish = { onFinish(workout.id) }, Modifier.fillMaxWidth())
            }
        }
    }
}

// Big rep number, sensor status and live tilt bar
@Composable
private fun RepCounterDisplay(
    state: LiveSetUiState,
    hasAccelerometer: Boolean,
    hasGyroscope: Boolean,
    modifier: Modifier = Modifier
) {
    val status = when {
        !hasAccelerometer -> "No accelerometer: use +1 / −1"
        state.isResting -> "Resting ${state.restSeconds / 60}:${"%02d".format(state.restSeconds % 60)} (phone still)"
        !hasGyroscope -> "Counting with motion (no gyroscope, so no rest timer)"
        else -> "Counting with motion"
    }
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(180.dp)
        ) {
            Column(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("${state.reps}", style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text("reps", color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
        AssistChip(onClick = {}, label = { Text(status) })
        Text("Tilt ${state.tiltAngle.roundToInt()}°", style = MaterialTheme.typography.labelLarge)
        LinearProgressIndicator(
            progress = { (state.tiltAngle / 90f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth(0.8f)
        )
    }
}

// Exercise picker, manual fixes, weight, sensitivity, save
@Composable
private fun SetControls(
    state: LiveSetUiState,
    viewModel: LiveSetViewModel,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            state.exercises.forEach { ex ->
                FilterChip(
                    selected = state.selectedExerciseId == ex.id,
                    onClick = { viewModel.selectExercise(ex.id) },
                    label = { Text(ex.name) }
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { viewModel.addRep(-1) }, modifier = Modifier.weight(1f)) { Text("−1 rep") }
            OutlinedButton(onClick = { viewModel.addRep(1) }, modifier = Modifier.weight(1f)) { Text("+1 rep") }
        }
        OutlinedTextField(
            value = state.weight,
            onValueChange = { v -> viewModel.onWeightChange(v.filter { it.isDigit() || it == '.' }) },
            label = { Text("Weight (kg)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            "Sensitivity: a rep counts when tilted past ${state.upAngle.roundToInt()}°",
            style = MaterialTheme.typography.bodyMedium
        )
        Slider(value = state.upAngle, onValueChange = viewModel::onSensitivityChange, valueRange = 30f..80f)
        Button(
            onClick = viewModel::saveSet,
            enabled = state.reps > 0 && state.selectedExerciseId != null && state.weight.toDoubleOrNull() != null,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Save set") }
        if (state.setsSaved > 0) {
            Text("${state.setsSaved} sets saved this session", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        OutlinedButton(onClick = onFinish, modifier = Modifier.fillMaxWidth()) { Text("Finish workout") }
    }
}

