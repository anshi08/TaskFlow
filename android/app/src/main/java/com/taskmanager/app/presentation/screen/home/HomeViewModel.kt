package com.taskmanager.app.presentation.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskmanager.app.data.repository.AuthRepository
import com.taskmanager.app.data.repository.TaskRepository
import com.taskmanager.app.domain.model.Task
import com.taskmanager.app.domain.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val taskRepo: TaskRepository,
    private val authRepo: AuthRepository
) : ViewModel() {
    private val _todayTasks    = MutableStateFlow<List<Task>>(emptyList())
    private val _overdueTasks  = MutableStateFlow<List<Task>>(emptyList())
    private val _upcomingTasks = MutableStateFlow<List<Task>>(emptyList())
    private val _user          = MutableStateFlow<User?>(null)
    private val _loading       = MutableStateFlow(false)

    val todayTasks    = _todayTasks.asStateFlow()
    val overdueTasks  = _overdueTasks.asStateFlow()
    val upcomingTasks = _upcomingTasks.asStateFlow()
    val user          = _user.asStateFlow()
    val loading       = _loading.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        _loading.value = true
        try {
            _user.value = authRepo.getCurrentUser()
            taskRepo.getTodayTasks().onSuccess  { _todayTasks.value   = it }
            taskRepo.getOverdueTasks().onSuccess { _overdueTasks.value  = it }
            taskRepo.getTasks(mapOf("limit" to "50"))
                .onSuccess { _upcomingTasks.value = it }
        } finally {
            _loading.value = false
        }
    }
}
