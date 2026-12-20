package com.example.kotlinproject.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotlinproject.data.Exercise
import com.example.kotlinproject.data.SetEntry
import com.example.kotlinproject.data.TrainRRepository
import com.example.kotlinproject.data.Workout
import com.example.kotlinproject.sensors.RepCounter
import com.example.kotlinproject.sensors.RestDetector
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
//this gets the ui state for the live set screen
data class LiveSetUiState(
    val workout: Workout? = null,             // most recent workout; sets are saved into it
    val exercises: List<Exercise> = emptyList(),
    val selectedExerciseId: Long? = null,
    val reps: Int = 0,
    val weight: String = "20",
    val tiltAngle: Float = 0f,                // live accelerometer value for the UI
    val upAngle: Float = 60f,                 // sensitivity
    val isResting: Boolean = false,           // from the gyroscope
    val restSeconds: Int = 0,
    val setsSaved: Int = 0
)

class LiveSetViewModel(private val repo: TrainRRepository) : ViewModel() {
    private val _state = MutableStateFlow(LiveSetUiState())
    val state: StateFlow<LiveSetUiState> = _state.asStateFlow()

    // Kept in the ViewModel so counting survives rotation
    private val repCounter = RepCounter()
    private val restDetector = RestDetector()
    private var restJob: Job? = null

    init {
        // Keep the latest workout and exercise list up to date from Room
        viewModelScope.launch {
            combine(repo.workouts, repo.exercises) { workouts, exercises ->
                workouts.firstOrNull() to exercises
            }.collect { (latest, exercises) ->
                _state.update { s ->
                    s.copy(
                        workout = latest,
                        exercises = exercises,
                        selectedExerciseId = s.selectedExerciseId ?: exercises.firstOrNull()?.id
                    )
                }
            }
        }
    }

    // ---- Sensor events (called from the screen) ----
    fun onAccelerometer(x: Float, y: Float, z: Float, timeMs: Long) {
        val repDone = repCounter.onSample(x, y, z, timeMs)
        _state.update {
            it.copy(tiltAngle = repCounter.currentAngle, reps = if (repDone) it.reps + 1 else it.reps)
        }
    }

    fun onGyroscope(x: Float, y: Float, z: Float, timeMs: Long) {
        if (restDetector.onGyroscope(x, y, z, timeMs)) {
            if (restDetector.isResting) startRestTimer() else stopRestTimer()
        }
    }

    private fun startRestTimer() {
        restJob?.cancel()
        _state.update { it.copy(isResting = true, restSeconds = 0) }
        restJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _state.update { it.copy(restSeconds = it.restSeconds + 1) }
            }
        }
    }
    //this rests the timer
    private fun stopRestTimer() {
        restJob?.cancel()
        _state.update { it.copy(isResting = false) }
    }

    //  User actions
    fun addRep(delta: Int) {
        _state.update { it.copy(reps = (it.reps + delta).coerceAtLeast(0)) }
    }
//selecing the exercise
    fun selectExercise(id: Long) {
        _state.update { it.copy(selectedExerciseId = id) }
    }
//saving the weight change to the state
    fun onWeightChange(value: String) {
        _state.update { it.copy(weight = value) }
    }
//chaning the sensetivity for the rep counter.
    fun onSensitivityChange(upAngle: Float) {
        repCounter.upAngle = upAngle
        repCounter.downAngle = upAngle / 2
        _state.update { it.copy(upAngle = upAngle) }
    }

    // Save the counted set to Room (CREATE), then reset the counter
    fun saveSet() {
        val s = _state.value
        val workout = s.workout ?: return
        val exerciseId = s.selectedExerciseId ?: return
        val kg = s.weight.toDoubleOrNull() ?: return
        if (s.reps == 0) return
        //launching the viewmodel scope so the data can be saved.
        viewModelScope.launch {
            repo.addSet(SetEntry(workoutId = workout.id, exerciseId = exerciseId, reps = s.reps, weightKg = kg))
            _state.update { it.copy(reps = 0, setsSaved = it.setsSaved + 1) }
        }
    }
}

