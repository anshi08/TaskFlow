package com.taskmanager.app.presentation.screen.reminder

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.taskmanager.app.domain.model.Reminder
import com.taskmanager.app.presentation.components.EmptyState
import com.taskmanager.app.presentation.components.LoadingOverlay
import com.taskmanager.app.presentation.theme.Primary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderScreen(
    navController: NavController,
    taskId: String,
    taskTitle: String = "Task",
    vm: ReminderViewModel = hiltViewModel()
) {
    val reminders by vm.reminders.collectAsState()
    val loading   by vm.loading.collectAsState()

    LaunchedEffect(taskId) { if (taskId.isNotEmpty()) vm.load(taskId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Reminders")
                        if (taskTitle.isNotEmpty()) {
                            Text(taskTitle, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(0.7f))
                        }
                    }
                },
                navigationIcon = {
                    IconButton({ navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->
        when {
            loading -> LoadingOverlay()
            reminders.isEmpty() -> EmptyState("No reminders set for this task")
            else -> LazyColumn(
                Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(reminders, key = { it.id }) { reminder ->
                    ReminderItem(reminder, onDelete = { vm.delete(taskId, reminder.id) })
                }
            }
        }
    }
}

@Composable
private fun ReminderItem(reminder: Reminder, onDelete: () -> Unit) {
    val time = reminder.remindAt.take(16).replace("T", "  ")
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Notifications, null, tint = Primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(time, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            if (reminder.isSent) {
                Text("Sent", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(0.5f))
            } else {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
