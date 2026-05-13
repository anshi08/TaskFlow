package com.taskmanager.app.presentation.screen.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskmanager.app.data.repository.AuthRepository
import com.taskmanager.app.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileStats(val total: Int, val completed: Int, val overdue: Int)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepo: AuthRepository,
    private val taskRepo: TaskRepository
) : ViewModel() {
    private val _userName  = MutableStateFlow("")
    private val _userEmail = MutableStateFlow("")
    private val _stats     = MutableStateFlow(ProfileStats(0, 0, 0))
    private val _loggedOut = MutableStateFlow(false)

    val userName  = _userName.asStateFlow()
    val userEmail = _userEmail.asStateFlow()
    val stats     = _stats.asStateFlow()
    val loggedOut = _loggedOut.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        _userName.value  = authRepo.getUserName()
        _userEmail.value = authRepo.getUserEmail()
        taskRepo.getTasks(mapOf("limit" to "200")).onSuccess { tasks ->
            val now = System.currentTimeMillis()
            _stats.value = ProfileStats(
                total     = tasks.size,
                completed = tasks.count { it.status.name == "COMPLETED" },
                overdue   = tasks.count { task ->
                    task.dueDate != null &&
                    task.status.name != "COMPLETED" &&
                    runCatching { java.time.Instant.parse(task.dueDate).toEpochMilli() < now }.getOrDefault(false)
                }
            )
        }
    }

    fun logout() = viewModelScope.launch {
        authRepo.logout()
        _loggedOut.value = true
    }
}
