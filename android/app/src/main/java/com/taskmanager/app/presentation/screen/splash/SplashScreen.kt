package com.taskmanager.app.presentation.screen.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.taskmanager.app.presentation.navigation.Screen
import com.taskmanager.app.presentation.theme.Primary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController, vm: SplashViewModel = hiltViewModel()) {
    val destination by vm.destination.collectAsState()

    LaunchedEffect(destination) {
        delay(1500)
        destination?.let {
            navController.navigate(it) { popUpTo(Screen.Splash.route) { inclusive = true } }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(Primary),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("✓", color = Color.White, fontSize = 56.sp, fontWeight = FontWeight.Bold)
            Text("TaskFlow", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("Stay on top of your day", color = Color.White.copy(alpha = 0.8f), fontSize = 15.sp)
        }
    }
}
