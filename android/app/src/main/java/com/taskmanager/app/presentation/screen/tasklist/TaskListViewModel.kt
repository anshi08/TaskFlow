package com.taskmanager.app.presentation.screen.tasklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskmanager.app.data.repository.TaskRepository
import com.taskmanager.app.domain.model.Task
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskListViewModel @Inject constructor(private val repo: TaskRepository) : ViewModel() {
    private val _tasks   = MutableStateFlow<List<Task>>(emptyList())
    private val _loading = MutableStateFlow(false)
    private val _error   = MutableStateFlow<String?>(null)
    private val _filter  = MutableStateFlow("All")
    private val _search  = MutableStateFlow("")

    val loading = _loading.asStateFlow()
    val error   = _error.asStateFlow()
    val filter  = _filter.asStateFlow()
    val search  = _search.asStateFlow()

    val tasks = combine(_tasks, _filter, _search) { tasks, filter, search ->
        tasks.filter { task ->
            val matchSearch = search.isEmpty() || task.title.contains(search, ignoreCase = true)
            val matchFilter = when (filter) {
                "Today"    -> task.dueDate?.startsWith(java.time.LocalDate.now().toString()) == true
                "High"     -> task.priority.name == "HIGH"
                "Overdue"  -> task.dueDate != null && task.dueDate < java.time.LocalDateTime.now().toString() && task.status.name != "COMPLETED"
                "Done"     -> task.status.name == "COMPLETED"
                else       -> true
            }
            matchSearch && matchFilter
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init { load() }

    fun load() = viewModelScope.launch {
        _loading.value = true
        try {
            repo.getTasks().onSuccess { _tasks.value = it }.onFailure { _error.value = it.message }
        } finally {
            _loading.value = false
        }
    }

    fun setFilter(f: String) { _filter.value = f }
    fun setSearch(s: String) { _search.value = s }

    fun deleteTask(id: String) = viewModelScope.launch {
        repo.deleteTask(id).onSuccess { _tasks.value = _tasks.value.filter { it.id != id } }
    }
}
