package com.taskmanager.app.presentation.screen.reminder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskmanager.app.data.repository.ReminderRepository
import com.taskmanager.app.domain.model.Reminder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReminderViewModel @Inject constructor(private val repo: ReminderRepository) : ViewModel() {
    private val _reminders = MutableStateFlow<List<Reminder>>(emptyList())
    private val _loading   = MutableStateFlow(false)
    private val _error     = MutableStateFlow<String?>(null)

    val reminders = _reminders.asStateFlow()
    val loading   = _loading.asStateFlow()
    val error     = _error.asStateFlow()

    fun load(taskId: String) = viewModelScope.launch {
        _loading.value = true
        repo.getReminders(taskId)
            .onSuccess { _reminders.value = it }
            .onFailure { _error.value = it.message }
        _loading.value = false
    }

    fun delete(taskId: String, reminderId: String) = viewModelScope.launch {
        repo.deleteReminder(taskId, reminderId)
            .onSuccess { _reminders.value = _reminders.value.filter { it.id != reminderId } }
            .onFailure { _error.value = it.message }
    }
}
