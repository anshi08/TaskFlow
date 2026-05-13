package com.taskmanager.app.presentation.screen.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskmanager.app.data.repository.CategoryRepository
import com.taskmanager.app.domain.model.Category
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryViewModel @Inject constructor(private val repo: CategoryRepository) : ViewModel() {
    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    private val _loading    = MutableStateFlow(false)
    private val _error      = MutableStateFlow<String?>(null)
    private val _showDialog = MutableStateFlow(false)

    val categories = _categories.asStateFlow()
    val loading    = _loading.asStateFlow()
    val error      = _error.asStateFlow()
    val showDialog = _showDialog.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        _loading.value = true
        repo.getCategories().onSuccess { _categories.value = it }.onFailure { _error.value = it.message }
        _loading.value = false
    }

    fun openDialog()  { _showDialog.value = true }
    fun closeDialog() { _showDialog.value = false }

    fun create(name: String, colorHex: String) = viewModelScope.launch {
        if (name.isBlank()) { _error.value = "Name is required"; return@launch }
        repo.createCategory(name.trim(), colorHex).onSuccess {
            _showDialog.value = false
            load()
        }.onFailure { _error.value = it.message }
    }

    fun delete(id: String) = viewModelScope.launch {
        repo.deleteCategory(id).onSuccess { load() }.onFailure { _error.value = it.message }
    }
}
