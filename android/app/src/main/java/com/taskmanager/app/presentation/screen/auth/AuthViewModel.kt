package com.taskmanager.app.presentation.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskmanager.app.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AuthState { object Idle : AuthState(); object Loading : AuthState()
    data class Success(val msg: String = "") : AuthState()
    data class Error(val msg: String) : AuthState() }

@HiltViewModel
class AuthViewModel @Inject constructor(private val repo: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state = _state.asStateFlow()

    fun login(email: String, password: String) = viewModelScope.launch {
        _state.value = AuthState.Loading
        repo.login(email, password).fold(
            onSuccess = { _state.value = AuthState.Success() },
            onFailure = { _state.value = AuthState.Error(it.message ?: "Login failed") }
        )
    }

    fun register(fullName: String, email: String, password: String) = viewModelScope.launch {
        _state.value = AuthState.Loading
        repo.register(fullName, email, password).fold(
            onSuccess = { _state.value = AuthState.Success() },
            onFailure = { _state.value = AuthState.Error(it.message ?: "Registration failed") }
        )
    }

    fun resetState() { _state.value = AuthState.Idle }
}
