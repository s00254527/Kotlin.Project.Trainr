package com.example.kotlinproject.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotlinproject.data.Exercise
import com.example.kotlinproject.data.SetEntry
import com.example.kotlinproject.data.TrainRRepository
import com.example.kotlinproject.data.Workout
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// History (start tab)
class HistoryViewModel(repo: TrainRRepository) : ViewModel() {
    val workouts: StateFlow<List<Workout>> =
        repo.workouts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

//  Workout detail
data class SetRow(val set: SetEntry, val exerciseName: String)

data class WorkoutDetailUiState(
    val workout: Workout? = null,
    val sets: List<SetRow> = emptyList(),
    val exercises: List<Exercise> = emptyList()   // for the "Add set" picker
)
//this is for the view model - getting the workout detials
class WorkoutDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repo: TrainRRepository
) : ViewModel() {
    private val id: Long = checkNotNull(savedStateHandle.get<Long>("workoutId"))

    // Joins the workout's sets with exercise names for display
    val uiState: StateFlow<WorkoutDetailUiState> =
        combine(repo.workoutWithSets(id), repo.exercises) { wws, exercises ->
            val names = exercises.associate { it.id to it.name }
            //the workout state
            WorkoutDetailUiState(
                workout = wws?.workout, //this is for the workout + annoyiung to figure out the workout
                sets = wws?.sets.orEmpty()
                    .sortedBy { it.timestamp }
                    .map { SetRow(it, names[it.exerciseId] ?: "Unknown") },
                exercises = exercises
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WorkoutDetailUiState())

    fun deleteWorkout(onDone: () -> Unit) {
        viewModelScope.launch {
            uiState.value.workout?.let { repo.deleteWorkout(it) }  // CASCADE removes its sets
            onDone()
        }
    }
//adding a new set
    fun addSet(exerciseId: Long, reps: Int, weightKg: Double) {
        viewModelScope.launch {
            repo.addSet(SetEntry(workoutId = id, exerciseId = exerciseId, reps = reps, weightKg = weightKg))
        }
    }
//updating a set
    fun updateSet(set: SetEntry, reps: Int, weightKg: Double) {
        viewModelScope.launch { repo.updateSet(set.copy(reps = reps, weightKg = weightKg)) }
    }
//deleting a set
    fun deleteSet(set: SetEntry) {
        viewModelScope.launch { repo.deleteSet(set) }
    }
}

// New / edit workout form
data class WorkoutFormState(
    val name: String = "",
    val notes: String = "",
    val dateMillis: Long = System.currentTimeMillis(),
    val nameError: Boolean = false
)

class WorkoutEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repo: TrainRRepository
) : ViewModel() {
    private val id: Long = savedStateHandle.get<Long>("workoutId") ?: -1L
    val isNew = id == -1L

    private val _form = MutableStateFlow(WorkoutFormState())
    val form: StateFlow<WorkoutFormState> = _form.asStateFlow()

    init {
        if (!isNew) viewModelScope.launch {
            repo.workoutWithSets(id).first()?.workout?.let { w ->
                _form.value = WorkoutFormState(w.name, w.notes, w.dateMillis)
            }
        }
    }

    fun onFormChange(change: (WorkoutFormState) -> WorkoutFormState) = _form.update(change)

    // onSaved receives the workout's id (new or existing)
    fun save(onSaved: (Long) -> Unit) {
        val f = _form.value
        if (f.name.isBlank()) {
            _form.update { it.copy(nameError = true) }
            return
        }
        // Save to db
        viewModelScope.launch {
            val savedId = repo.saveWorkout(
                Workout(id = if (isNew) 0 else id, name = f.name.trim(), dateMillis = f.dateMillis, notes = f.notes.trim())
            )
            onSaved(savedId)
        }
    }
}

