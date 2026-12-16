package com.example.kotlinproject.ui



import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kotlinproject.TrainRApplication
import com.example.kotlinproject.ui.viewmodel.ExerciseDetailViewModel
import com.example.kotlinproject.ui.viewmodel.HistoryViewModel
import com.example.kotlinproject.ui.viewmodel.WorkoutDetailViewModel
import com.example.kotlinproject.ui.viewmodel.WorkoutEditViewModel

import com.example.kotlinproject.ui.viewmodel.ExerciseListViewModel

//for the camrea view model
import com.example.kotlinproject.ui.viewmodel.CameraViewModel

// One place that knows how to build every ViewModel in the app
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { ExerciseListViewModel(trainRApp().repository) }
        initializer { ExerciseDetailViewModel(createSavedStateHandle(), trainRApp().repository) }
        initializer {
            ExerciseDetailViewModel.ExerciseEditViewModel(
                createSavedStateHandle(),
                trainRApp().repository
            )
        }
        initializer { HistoryViewModel(trainRApp().repository) }
        initializer { WorkoutDetailViewModel(createSavedStateHandle(), trainRApp().repository) }
        initializer { WorkoutEditViewModel(createSavedStateHandle(), trainRApp().repository) }
        initializer { CameraViewModel(createSavedStateHandle(), trainRApp().repository) }
    }
}

// Gets our TrainRApplication (which holds the repository) from the ViewModel's extras
fun CreationExtras.trainRApp(): TrainRApplication =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TrainRApplication