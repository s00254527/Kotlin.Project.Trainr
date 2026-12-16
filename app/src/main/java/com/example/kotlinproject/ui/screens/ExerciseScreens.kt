package com.example.kotlinproject.ui.screens



import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.kotlinproject.ui.AppViewModelProvider
import com.example.kotlinproject.ui.viewmodel.ExerciseDetailViewModel
import com.example.kotlinproject.ui.viewmodel.ExerciseListViewModel
import java.io.File

private val muscleGroups = listOf("Chest", "Back", "Legs", "Shoulders", "Arms", "Core")
private val equipmentTypes = listOf("Barbell", "Dumbbell", "Machine", "Bodyweight")

// ---------- Exercise library (tab) : READ ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseListScreen(
    onOpen: (Long) -> Unit,
    onAdd: () -> Unit,
    viewModel: ExerciseListViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { TopAppBar(title = { Text("Exercises") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, contentDescription = "Add exercise") }
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                label = { Text("Search exercises") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            if (state.exercises.isEmpty()) {
                Text("No exercises found. Tap + to add one.", style = MaterialTheme.typography.bodyLarge)
            }
            // Adaptive grid: 1 column in portrait, 2+ in landscape automatically
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 280.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 88.dp)  // room for the FAB
            ) {
                items(state.exercises, key = { it.id }) { ex ->
                    Card(onClick = { onOpen(ex.id) }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(ex.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${ex.muscleGroup} · ${ex.equipment} · ${ex.targetSets} × ${ex.targetReps}",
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

// ---------- Exercise detail : READ + DELETE ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onTakePhoto: (Long) -> Unit,//this is for taking photos
    viewModel: ExerciseDetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val exercise by viewModel.exercise.collectAsStateWithLifecycle()
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) } // survives rotation

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(exercise?.name ?: "Exercise") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                },
                actions = {
                    IconButton(onClick = { exercise?.let { onEdit(it.id) } }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit exercise")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete exercise")
                    }
                }
            )
        }
    ) { padding ->
        val e = exercise
        Column(
            Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (e == null) {
                Text("Exercise not found")
            } else {
                Text("Muscle group: ${e.muscleGroup}", style = MaterialTheme.typography.bodyLarge)
                Text("Equipment: ${e.equipment}", style = MaterialTheme.typography.bodyLarge)
                Text("Target: ${e.targetSets} sets × ${e.targetReps} reps", style = MaterialTheme.typography.bodyLarge)
                // In-app display of the CameraX photo
                if (e.photoPath != null) {
                    AsyncImage(
                        model = File(e.photoPath),
                        contentDescription = "Photo of ${e.name}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(240.dp).clip(MaterialTheme.shapes.large)
                    )
                } else {
                    Text("No photo yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedButton(onClick = { onTakePhoto(e.id) }) {
                    Text(if (e.photoPath == null) "Take photo" else "Retake photo")
                }

            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete exercise?") },
            text = { Text("This also deletes every set logged for this exercise.") },
            confirmButton = {
                TextButton(onClick = { showDeleteDialog = false; viewModel.delete(onDone = onBack) }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") } }
        )
    }
}

// ---------- Add / edit exercise : CREATE + UPDATE ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseEditScreen(
    onDone: () -> Unit,
    onAddPhoto: () -> Unit,
    viewModel: ExerciseDetailViewModel.ExerciseEditViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isNew) "New exercise" else "Edit exercise") },
                navigationIcon = {
                    IconButton(onClick = onDone) { Icon(Icons.Default.Close, contentDescription = "Cancel") }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxWidth()
                .wrapContentWidth() // centre the form
                .widthIn(max = 600.dp) // don't stretch fields across a wide screen
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            OutlinedTextField(
                value = form.name,
                onValueChange = { v -> viewModel.onFormChange { it.copy(name = v, nameError = false) } },
                label = { Text("Exercise name") },
                isError = form.nameError,
                supportingText = { if (form.nameError) Text("Name is required") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Muscle group", style = MaterialTheme.typography.labelLarge)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                muscleGroups.forEach { g ->
                    FilterChip(
                        selected = form.muscleGroup == g,
                        onClick = { viewModel.onFormChange { it.copy(muscleGroup = g) } },
                        label = { Text(g) }
                    )
                }
            }

            Text("Equipment", style = MaterialTheme.typography.labelLarge)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                equipmentTypes.forEach { t ->
                    FilterChip(
                        selected = form.equipment == t,
                        onClick = { viewModel.onFormChange { it.copy(equipment = t) } },
                        label = { Text(t) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = form.targetSets,
                    onValueChange = { v -> viewModel.onFormChange { it.copy(targetSets = v.filter(Char::isDigit)) } },
                    label = { Text("Target sets") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = form.targetReps,
                    onValueChange = { v -> viewModel.onFormChange { it.copy(targetReps = v.filter(Char::isDigit)) } },
                    label = { Text("Target reps") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            // Photos need a saved exercise to attach to, so only show when editing
            if (!viewModel.isNew) {
                OutlinedButton(onClick = onAddPhoto, modifier = Modifier.fillMaxWidth()) { Text("Add photo") }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onDone, modifier = Modifier.weight(1f)) { Text("Cancel") }
                Button(onClick = { viewModel.save(onSaved = onDone) }, modifier = Modifier.weight(1f)) { Text("Save") }
            }
        }
    }
}