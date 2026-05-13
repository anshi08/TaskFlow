package com.taskmanager.app.presentation.screen.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskmanager.app.data.repository.AuthRepository
import com.taskmanager.app.presentation.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(private val authRepo: AuthRepository) : ViewModel() {
    private val _destination = MutableStateFlow<String?>(null)
    val destination = _destination.asStateFlow()

    init {
        viewModelScope.launch {
            val loggedIn     = authRepo.isLoggedIn.first()
            val onboardingOk = authRepo.isOnboardingDone()
            _destination.value = when {
                loggedIn     -> Screen.Home.route
                onboardingOk -> Screen.Login.route
                else         -> Screen.Onboarding.route
            }
        }
    }
}
