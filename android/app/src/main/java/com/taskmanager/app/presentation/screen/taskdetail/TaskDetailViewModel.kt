package com.taskmanager.app.presentation.screen.taskdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskmanager.app.data.repository.TaskRepository
import com.taskmanager.app.domain.model.Task
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskDetailViewModel @Inject constructor(private val repo: TaskRepository) : ViewModel() {
    private val _task    = MutableStateFlow<Task?>(null)
    private val _loading = MutableStateFlow(true)
    private val _deleted = MutableStateFlow(false)
    val task    = _task.asStateFlow()
    val loading = _loading.asStateFlow()
    val deleted = _deleted.asStateFlow()

    fun load(id: String) = viewModelScope.launch {
        _loading.value = true
        repo.getTaskById(id).onSuccess { _task.value = it }
        _loading.value = false
    }

    fun updateStatus(id: String, status: String) = viewModelScope.launch {
        repo.patchStatus(id, status).onSuccess { _task.value = it }
    }

    fun delete(id: String) = viewModelScope.launch {
        repo.deleteTask(id).onSuccess { _deleted.value = true }
    }
}
