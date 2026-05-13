package com.taskmanager.app.presentation.screen.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.taskmanager.app.presentation.navigation.Screen
import com.taskmanager.app.presentation.theme.Primary

@Composable
fun ProfileScreen(navController: NavController, vm: ProfileViewModel = hiltViewModel()) {
    val userName  by vm.userName.collectAsState()
    val userEmail by vm.userEmail.collectAsState()
    val stats     by vm.stats.collectAsState()
    val loggedOut by vm.loggedOut.collectAsState()

    val currentEntry by navController.currentBackStackEntryAsState()
    LaunchedEffect(currentEntry) {
        if (currentEntry?.destination?.route == "profile") vm.load()
    }

    LaunchedEffect(loggedOut) {
        if (loggedOut) navController.navigate(Screen.Login.route) {
            popUpTo(0) { inclusive = true }
        }
    }

    Column(Modifier.verticalScroll(rememberScrollState())) {
        // Blue header
        Box(
            Modifier
                .fillMaxWidth()
                .background(Primary)
                .padding(top = 48.dp, bottom = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(72.dp).clip(CircleShape).background(Color.White.copy(0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        userName.firstOrNull()?.uppercaseChar()?.toString() ?: "U",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White, fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(userName.ifBlank { "User" }, style = MaterialTheme.typography.titleLarge,
                    color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(userEmail, style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(0.8f))
            }
        }

        // Stats row
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(stats.total.toString(), "Total")
            VerticalDivider(Modifier.height(40.dp))
            StatItem(stats.completed.toString(), "Done")
            VerticalDivider(Modifier.height(40.dp))
            StatItem(stats.overdue.toString(), "Overdue")
        }

        HorizontalDivider()
        Spacer(Modifier.height(8.dp))

        ProfileRow(icon = Icons.Default.Settings, label = "Settings") {
            navController.navigate(Screen.Settings.route)
        }
        ProfileRow(icon = Icons.Default.Notifications, label = "Notification Preferences") {}
        ProfileRow(icon = Icons.Default.Info, label = "About") {}

        Spacer(Modifier.height(8.dp))
        HorizontalDivider()
        Spacer(Modifier.height(8.dp))

        ProfileRow(
            icon = Icons.Default.Logout,
            label = "Log Out",
            tint = MaterialTheme.colorScheme.error,
            onClick = vm::logout
        )
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun StatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
    }
}

@Composable
private fun ProfileRow(
    icon: ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Surface(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(16.dp))
            Text(label, style = MaterialTheme.typography.bodyLarge, color = tint,
                modifier = Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, null,
                tint = MaterialTheme.colorScheme.onSurface.copy(0.3f),
                modifier = Modifier.size(18.dp))
        }
    }
}
