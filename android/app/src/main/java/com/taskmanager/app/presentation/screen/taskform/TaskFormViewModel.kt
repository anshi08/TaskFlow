package com.taskmanager.app.presentation.screen.taskform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskmanager.app.data.remote.dto.CreateTaskRequest
import com.taskmanager.app.data.repository.CategoryRepository
import com.taskmanager.app.data.repository.ReminderRepository
import com.taskmanager.app.data.repository.TaskRepository
import com.taskmanager.app.domain.model.Category
import com.taskmanager.app.domain.model.Priority
import com.taskmanager.app.domain.model.Task
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskFormViewModel @Inject constructor(
    private val taskRepo: TaskRepository,
    private val catRepo: CategoryRepository,
    private val remRepo: ReminderRepository
) : ViewModel() {
    private val _saved      = MutableStateFlow(false)
    private val _loading    = MutableStateFlow(false)
    private val _error      = MutableStateFlow<String?>(null)
    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    private val _task       = MutableStateFlow<Task?>(null)

    val saved      = _saved.asStateFlow()
    val loading    = _loading.asStateFlow()
    val error      = _error.asStateFlow()
    val categories = _categories.asStateFlow()
    val task       = _task.asStateFlow()

    init { viewModelScope.launch { catRepo.getCategories().onSuccess { _categories.value = it } } }

    fun loadTask(id: String) = viewModelScope.launch {
        taskRepo.getTaskById(id).onSuccess { _task.value = it }
    }

    fun save(taskId: String?, title: String, description: String, priority: Priority,
             categoryId: String?, dueDate: String?, reminderTimes: List<String>) {
        if (title.isBlank()) { _error.value = "Title is required"; return }
        viewModelScope.launch {
            _loading.value = true
            val request = CreateTaskRequest(title.trim(), description.trim().ifEmpty { null },
                priority.name, categoryId, dueDate)
            val result = if (taskId == null) taskRepo.createTask(request)
                         else taskRepo.updateTask(taskId, request)
            result.onSuccess { task ->
                reminderTimes.forEach { remRepo.createReminder(task.id, it) }
                _saved.value = true
            }.onFailure { _error.value = it.message }
            _loading.value = false
        }
    }
}
