package com.example.kotlinproject.ui.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.kotlinproject.TrainRApplication
import com.example.kotlinproject.work.PhotoCleanupWorker
import com.example.kotlinproject.work.WorkScheduler
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val reminderEnabled: Boolean = false,
    val reminderDays: Int = 2,
    val cleanupMessage: String? = null
)

class SettingsViewModel(private val app: TrainRApplication) : ViewModel() {
    private val settings = app.settings
    private val cleanupMessage = MutableStateFlow<String?>(null)
    private var cleanupJob: Job? = null

    val uiState: StateFlow<SettingsUiState> =
        combine(settings.reminderEnabled, settings.reminderDays, cleanupMessage) { on, days, msg ->
            SettingsUiState(on, days, msg)
        }.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5_000),
            SettingsUiState(settings.reminderEnabled.value, settings.reminderDays.value)
        )

    fun onReminderToggle(enabled: Boolean) {
        settings.setReminderEnabled(enabled)
        if (enabled) WorkScheduler.scheduleReminder(app) else WorkScheduler.cancelReminder(app)
    }

    fun onDaysChange(days: Int) = settings.setReminderDays(days)

    fun testReminderNow() = WorkScheduler.runReminderNow(app)

    fun runCleanupNow() {
        val id = WorkScheduler.runCleanupNow(app)
        cleanupJob?.cancel()
        cleanupJob = viewModelScope.launch {
            WorkManager.getInstance(app).getWorkInfoByIdFlow(id).collect { info ->
                cleanupMessage.value = when (info?.state) {
                    WorkInfo.State.ENQUEUED -> "Clean-up queued…"
                    WorkInfo.State.RUNNING -> "Cleaning up…"
                    WorkInfo.State.SUCCEEDED -> "Removed ${info.outputData.getInt(PhotoCleanupWorker.KEY_DELETED, 0)} unused photo(s)"
                    WorkInfo.State.FAILED -> "Clean-up failed"
                    else -> null
                }
            }
        }
    }
}
