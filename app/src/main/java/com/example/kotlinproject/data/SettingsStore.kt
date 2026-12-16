package com.example.kotlinproject.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
//these are all of the settings that are on the settings page,
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("trainr_settings", Context.MODE_PRIVATE)
//enabling reminders for the gym
    private val _reminderEnabled = MutableStateFlow(prefs.getBoolean(KEY_ENABLED, false))
    val reminderEnabled: StateFlow<Boolean> = _reminderEnabled.asStateFlow()
    //setting the days for the reminder
    private val _reminderDays = MutableStateFlow(prefs.getInt(KEY_DAYS, 2))
    val reminderDays: StateFlow<Int> = _reminderDays.asStateFlow()
//this is for the reminder
    fun setReminderEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
        _reminderEnabled.value = enabled
    }
//this is the functions to enable them
    fun setReminderDays(days: Int) {
        prefs.edit().putInt(KEY_DAYS, days).apply()
        _reminderDays.value = days
    }
    //this is for the light and dark mode
    private val _themeMode = MutableStateFlow(prefs.getString(KEY_THEME, "system") ?: "system")
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    fun setThemeMode(mode: String) {
        prefs.edit().putString(KEY_THEME, mode).apply()
        _themeMode.value = mode
    }



//these are the keys for the settings
    companion object {
        //adding light and dark mode
         private const val KEY_THEME = "theme_mode"
        //reminders
        private const val KEY_ENABLED = "reminder_enabled"
        private const val KEY_DAYS = "reminder_days"

    }
}

