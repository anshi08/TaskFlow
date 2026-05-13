package com.taskmanager.app.presentation.screen.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController, vm: SettingsViewModel = hiltViewModel()) {
    val notifEnabled by vm.notifEnabled.collectAsState()
    val darkMode     by vm.darkMode.collectAsState()
    val soundEnabled by vm.soundEnabled.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = { IconButton({ navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            SettingsSectionHeader("PREFERENCES")
            ToggleRow(
                icon = Icons.Default.Notifications,
                label = "Push Notifications",
                subtitle = "Receive task reminders",
                checked = notifEnabled,
                onToggle = vm::toggleNotif
            )
            HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            ToggleRow(
                icon = Icons.Default.DarkMode,
                label = "Dark Mode",
                subtitle = "Switch app appearance",
                checked = darkMode,
                onToggle = vm::toggleDark
            )
            HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            ToggleRow(
                icon = Icons.Default.VolumeUp,
                label = "Sound",
                subtitle = "Notification sounds",
                checked = soundEnabled,
                onToggle = vm::toggleSound
            )

            Spacer(Modifier.height(16.dp))
            SettingsSectionHeader("ABOUT")
            ListItem(
                headlineContent = { Text("Version") },
                trailingContent = { Text("1.0.0", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(0.6f)) }
            )
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
    )
}

@Composable
private fun ToggleRow(
    icon: ImageVector,
    label: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    ListItem(
        headlineContent = { Text(label) },
        supportingContent = { Text(subtitle, style = MaterialTheme.typography.bodySmall) },
        leadingContent = { Icon(icon, null, tint = MaterialTheme.colorScheme.primary) },
        trailingContent = { Switch(checked = checked, onCheckedChange = { onToggle() }) }
    )
}
