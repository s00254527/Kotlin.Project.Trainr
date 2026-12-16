package com.example.kotlinproject.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kotlinproject.data.Exercise
import com.example.kotlinproject.ui.AppViewModelProvider
import com.example.kotlinproject.ui.viewmodel.HistoryViewModel
import com.example.kotlinproject.ui.viewmodel.WorkoutDetailViewModel
import com.example.kotlinproject.ui.viewmodel.WorkoutEditViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

//these are for the other states in different roations
import com.example.kotlinproject.ui.isLandscape
import com.example.kotlinproject.ui.viewmodel.SetRow
import com.example.kotlinproject.ui.viewmodel.WorkoutDetailUiState

// Helpers for display
fun formatDate(millis: Long): String =
    SimpleDateFormat("EEE d MMM yyyy", Locale.getDefault()).format(Date(millis))

fun formatWeight(kg: Double): String =
    if (kg % 1.0 == 0.0) kg.toInt().toString() else kg.toString()

// ---------- Workout history (start tab) : READ ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onOpen: (Long) -> Unit,
    onAdd: () -> Unit,
    viewModel: HistoryViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val workouts by viewModel.workouts.collectAsStateWithLifecycle()
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { TopAppBar(title = { Text("TrainR") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, contentDescription = "Start workout") }
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            if (workouts.isEmpty()) {
                Text("No workouts yet. Tap + to start one.", style = MaterialTheme.typography.bodyLarge)
            }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 280.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 88.dp)
            ) {
                items(workouts, key = { it.id }) { w ->
                    Card(onClick = { onOpen(w.id) }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(w.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                formatDate(w.dateMillis),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------- New / edit workout : CREATE + UPDATE ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutEditScreen(
    onCancel: () -> Unit,
    onSaved: (Long) -> Unit,
    viewModel: WorkoutEditViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isNew) "New workout" else "Edit workout") },
                navigationIcon = {
                    IconButton(onClick = onCancel) { Icon(Icons.Default.Close, contentDescription = "Cancel") }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxWidth()
                .wrapContentWidth()// centre the form
                .widthIn(max = 600.dp)// don't stretch fields across a wide screen
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            OutlinedTextField(
                value = form.name,
                onValueChange = { v -> viewModel.onFormChange { it.copy(name = v, nameError = false) } },
                label = { Text("Workout name") },
                isError = form.nameError,
                supportingText = { if (form.nameError) Text("Name is required") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Date: ${formatDate(form.dateMillis)}", style = MaterialTheme.typography.bodyLarge)
            OutlinedTextField(
                value = form.notes,
                onValueChange = { v -> viewModel.onFormChange { it.copy(notes = v) } },
                label = { Text("Notes (optional)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) { Text("Cancel") }
                Button(onClick = { viewModel.save(onSaved) }, modifier = Modifier.weight(1f)) {
                    Text(if (viewModel.isNew) "Save and start" else "Save")
                }
            }
        }
    }
}

// ---------- Workout detail : READ + DELETE workout, CRUD on sets ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    viewModel: WorkoutDetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteWorkout by rememberSaveable { mutableStateOf(false) }
    var showAddSet by rememberSaveable { mutableStateOf(false) }
    var editingSetId by rememberSaveable { mutableStateOf<Long?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.workout?.name ?: "Workout") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                },
                actions = {
                    IconButton(onClick = { state.workout?.let { onEdit(it.id) } }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit workout")
                    }
                    IconButton(onClick = { showDeleteWorkout = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete workout")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddSet = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add set") }
            )
        }
    ) { padding ->
        if (isLandscape()) {
            // Landscape: info on the left, sets on the right
            Row(
                Modifier.padding(padding).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                WorkoutInfo(state, Modifier.weight(1f))
                SetList(state.sets, onSetClick = { editingSetId = it }, modifier = Modifier.weight(2f))
            }
        } else {
            // Portrait: info above the sets
            Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
                WorkoutInfo(state)
                Spacer(Modifier.height(8.dp))
                SetList(state.sets, onSetClick = { editingSetId = it }, modifier = Modifier.weight(1f))
            }
        }
    }

    // Delete workout confirmation
    if (showDeleteWorkout) {
        AlertDialog(
            onDismissRequest = { showDeleteWorkout = false },
            title = { Text("Delete workout?") },
            text = { Text("All sets in this workout will be deleted too.") },
            confirmButton = {
                TextButton(onClick = { showDeleteWorkout = false; viewModel.deleteWorkout(onDone = onBack) }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeleteWorkout = false }) { Text("Cancel") } }
        )
    }

    // Add set: CREATE
    if (showAddSet) {
        SetDialog(
            title = "Add set",
            exercises = state.exercises,
            initialExerciseId = null,
            initialReps = "",
            initialWeight = "",
            onConfirm = { exId, reps, kg -> viewModel.addSet(exId, reps, kg); showAddSet = false },
            onDelete = null,
            onDismiss = { showAddSet = false }
        )
    }

    // Edit set: UPDATE + DELETE
    val editing = state.sets.firstOrNull { it.set.id == editingSetId }?.set
    if (editing != null) {
        SetDialog(
            title = "Edit set",
            exercises = emptyList(),               // exercise can't change when editing
            initialExerciseId = editing.exerciseId,
            initialReps = editing.reps.toString(),
            initialWeight = formatWeight(editing.weightKg),
            onConfirm = { _, reps, kg -> viewModel.updateSet(editing, reps, kg); editingSetId = null },
            onDelete = { viewModel.deleteSet(editing); editingSetId = null },
            onDismiss = { editingSetId = null }
        )
    }
}

// ---------- Reusable add / edit set dialog ----------
@Composable
fun SetDialog(
    title: String,
    exercises: List<Exercise>,
    initialExerciseId: Long?,
    initialReps: String,
    initialWeight: String,
    onConfirm: (exerciseId: Long, reps: Int, weightKg: Double) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    var exerciseId by rememberSaveable { mutableStateOf(initialExerciseId ?: exercises.firstOrNull()?.id) }
    var reps by rememberSaveable { mutableStateOf(initialReps) }
    var weight by rememberSaveable { mutableStateOf(initialWeight) }
    val valid = exerciseId != null && reps.toIntOrNull() != null && weight.toDoubleOrNull() != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (exercises.isNotEmpty()) {
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        exercises.forEach { ex ->
                            FilterChip(
                                selected = exerciseId == ex.id,
                                onClick = { exerciseId = ex.id },
                                label = { Text(ex.name) }
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = reps,
                        onValueChange = { reps = it.filter(Char::isDigit) },
                        label = { Text("Reps") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Weight (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = { exerciseId?.let { onConfirm(it, reps.toInt(), weight.toDouble()) } }
            ) { Text("Save") }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}

// Workout date, notes and set count
@Composable
private fun WorkoutInfo(state: WorkoutDetailUiState, modifier: Modifier = Modifier) {
    Column(modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        state.workout?.let { w ->
            Text(formatDate(w.dateMillis), style = MaterialTheme.typography.bodyLarge)
            if (w.notes.isNotBlank()) Text(w.notes, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("${state.sets.size} sets", style = MaterialTheme.typography.titleMedium)
        if (state.sets.isEmpty()) Text("No sets yet. Tap Add set.")
    }
}

// Scrollable list of sets; tapping one opens the edit dialog
@Composable
private fun SetList(sets: List<SetRow>, onSetClick: (Long) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 88.dp)
    ) {
        items(sets, key = { it.set.id }) { row ->
            Card(onClick = { onSetClick(row.set.id) }, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(row.exerciseName, style = MaterialTheme.typography.titleMedium)
                    Text("${row.set.reps} reps × ${formatWeight(row.set.weightKg)} kg")
                }
            }
        }
    }
}