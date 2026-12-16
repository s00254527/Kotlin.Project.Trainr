package com.example.kotlinproject.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotlinproject.data.TrainRRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class CameraViewModel(
    savedStateHandle: SavedStateHandle,
    private val repo: TrainRRepository
) : ViewModel() {
    private val exerciseId: Long = checkNotNull(savedStateHandle.get<Long>("exerciseId"))

    // Path of the photo just taken (null = still showing the live preview).
    // Kept in the ViewModel so the review survives rotation.
    private val _capturedPath = MutableStateFlow<String?>(null)
    val capturedPath: StateFlow<String?> = _capturedPath.asStateFlow()

    fun onCaptured(path: String) { _capturedPath.value = path }

    // Throw away the unwanted photo file and go back to the preview
    fun retake() {
        _capturedPath.value?.let { File(it).delete() }
        _capturedPath.value = null
    }

    // Save the photo path to the exercise in Room
    fun usePhoto(onDone: () -> Unit) {
        val path = _capturedPath.value ?: return
        viewModelScope.launch {
            repo.setExercisePhoto(exerciseId, path)
            onDone()
        }
    }
}