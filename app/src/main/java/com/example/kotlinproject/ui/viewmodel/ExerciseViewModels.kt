package com.example.kotlinproject.ui.viewmodel

import android.R.attr.query
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotlinproject.data.Exercise
import com.example.kotlinproject.data.TrainRRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

//so this is the exercise list that I have to implement
//but befoer this I want to push to github
data class ExerciseListUiState(
    val exercises:List<Exercise> = emptyList(),//creating an empty list
    //and leaving the query blank
    val query : String =""
)

class ExerciseListViewModel(private val repo: TrainRRepository) : ViewModel() {
    private val query = MutableStateFlow("")

    // Combines the database list with the search text into one UI state
    val uiState: StateFlow<ExerciseListUiState> =
        combine(repo.exercises, query) { list, q ->
            ExerciseListUiState(list.filter { it.name.contains(q, ignoreCase = true) }, q)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExerciseListUiState())

    init {
        viewModelScope.launch { repo.seedIfEmpty() } // starter exercises on first run
    }

    fun onQueryChange(q: String) { query.value = q }
}
//this is the exercise detail view model
class ExerciseDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repo:TrainRRepository
): ViewModel() {
    //navigations putting the route argument into savedStatehandle automatically so we don't have to
    private val id: Long = checkNotNull(savedStateHandle.get<Long>("exerciseId"))

    val exercise: StateFlow<Exercise?> = repo.exercise(id)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    //this is ot delete the exercises
    fun delete(onDone: () -> Unit) {
        viewModelScope.launch {
            exercise.value?.let { repo.deleteExercise(it) }
            onDone()
        }
    }

    //adding exercise /edit form
    //this is just some smaple data for the users to see so they have
    //an idaea of what to input.
    data class ExerciseFormState(
        val name: String = "",
        val muscleGroup: String = "Chest",
        val equipment: String = "Barbell",
        val targetSets: String = "3",//this is so the text field can be empty while typing
        val targetReps: String = "10",
        val photoPath: String? = null,
        val nameError: Boolean = false,
    )

    class ExerciseEditViewModel(
        savedStateHandle: SavedStateHandle,
        private val repo: TrainRRepository
    ) : ViewModel() {
        private val id: Long = savedStateHandle.get<Long>("exerciseId") ?: -1L
        val isNew = id == -1L


        //form lives in teh viewmodel so typed text survies rotation and such
        private val _form = MutableStateFlow(ExerciseFormState())
        val form: StateFlow<ExerciseFormState> = _form.asStateFlow()

        init {
            if (!isNew) viewModelScope.launch {
                repo.exercise(id).first()?.let { e ->
                    _form.value = ExerciseFormState(
                        e.name, e.muscleGroup, e.equipment,
                        e.targetSets.toString(),
                        e.targetReps.toString(), e.photoPath
                    )

                }
            }
        }

        fun onFormChange(change: (ExerciseFormState) -> ExerciseFormState) = _form.update(change)

        fun save(onSaved: () -> Unit) {
            val f = _form.value
            if (f.name.isBlank()) {                       // validation
                _form.update { it.copy(nameError = true) }
                return
            }
            //this is on launch of save exercise.
            viewModelScope.launch {
                repo.saveExercise(
                    Exercise(
                        id = if (isNew) 0 else id,          // 0 = insert, real id = update
                        name = f.name.trim(),
                        muscleGroup = f.muscleGroup,
                        equipment = f.equipment,
                        targetSets = f.targetSets.toIntOrNull() ?: 3,
                        targetReps = f.targetReps.toIntOrNull() ?: 10,
                        photoPath = f.photoPath
                    )
                )
                onSaved()
            }
        }
    }
}