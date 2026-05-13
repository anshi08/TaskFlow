package com.taskmanager.app.presentation.screen.taskdetail

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.taskmanager.app.domain.model.Status
import com.taskmanager.app.presentation.components.*
import com.taskmanager.app.presentation.navigation.Screen
import com.taskmanager.app.presentation.theme.HighPriority
import com.taskmanager.app.presentation.theme.Primary

@Composable
fun TaskDetailScreen(navController: NavController, taskId: String, vm: TaskDetailViewModel = hiltViewModel()) {
    val task    by vm.task.collectAsState()
    val loading by vm.loading.collectAsState()
    val deleted by vm.deleted.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(taskId) { vm.load(taskId) }
    LaunchedEffect(deleted) { if (deleted) navController.popBackStack() }

    if (loading) { LoadingOverlay(); return }
    val t = task ?: return

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Task") },
            text  = { Text("Are you sure you want to delete \"${t.title}\"?") },
            confirmButton = {
                TextButton(onClick = { vm.delete(t.id); showDeleteDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = HighPriority)) { Text("Delete") }
            },
            dismissButton = { TextButton({ showDeleteDialog = false }) { Text("Cancel") } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Task Detail") },
                navigationIcon = { IconButton({ navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } },
                actions = { IconButton({ navController.navigate(Screen.TaskForm.route(t.id)) }) { Icon(Icons.Default.Edit, "Edit") } }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PriorityBadge(t.priority)
                t.category?.let { CategoryChip(it.name, it.colorHex) }
            }
            Spacer(Modifier.height(12.dp))
            Text(t.title, style = MaterialTheme.typography.headlineMedium)
            if (!t.description.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(t.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(0.7f))
            }
            Spacer(Modifier.height(20.dp))
            Text("Status", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
            Spacer(Modifier.height(6.dp))
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                Status.values().forEachIndexed { i, s ->
                    SegmentedButton(selected = t.status == s,
                        onClick = { vm.updateStatus(t.id, s.name) },
                        shape = SegmentedButtonDefaults.itemShape(i, Status.values().size)) {
                        Text(s.name.replace("_", " "), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            HorizontalDivider()
            if (t.dueDate != null) {
                ListItem(headlineContent = { Text(t.dueDate.take(16).replace("T", "  ")) },
                    leadingContent = { Icon(Icons.Default.CalendarToday, null, tint = Primary) },
                    overlineContent = { Text("Due Date") })
                HorizontalDivider()
            }
            if (t.reminders.isNotEmpty()) {
                ListItem(headlineContent = { Text("${t.reminders.size} reminder${if (t.reminders.size > 1) "s" else ""} set") },
                    leadingContent = { Icon(Icons.Default.Notifications, null, tint = Primary) },
                    overlineContent = { Text("Reminders") })
                HorizontalDivider()
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick = { showDeleteDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = HighPriority.copy(0.1f), contentColor = HighPriority)) {
                Icon(Icons.Default.Delete, null)
                Spacer(Modifier.width(8.dp))
                Text("Delete Task")
            }
        }
    }
}
