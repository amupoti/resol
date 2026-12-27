package com.marcel.harmoningo.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.marcel.harmoningo.ReminderScheduler
import com.marcel.harmoningo.data.SettingsRepository

class AppViewModelFactory(
    private val repository: SettingsRepository,
    private val reminderScheduler: ReminderScheduler,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        AppViewModel(repository, reminderScheduler) as T
}
