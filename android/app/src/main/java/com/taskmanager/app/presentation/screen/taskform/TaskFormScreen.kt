package com.taskmanager.app.presentation.screen.taskform

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.taskmanager.app.domain.model.Priority
import com.taskmanager.app.presentation.theme.*
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskFormScreen(navController: NavController, taskId: String? = null, vm: TaskFormViewModel = hiltViewModel()) {
    var title       by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priority    by remember { mutableStateOf(Priority.MEDIUM) }
    var categoryId  by remember { mutableStateOf<String?>(null) }
    var dueDate     by remember { mutableStateOf<String?>(null) }
    var reminders   by remember { mutableStateOf<List<String>>(emptyList()) }
    var showCatMenu by remember { mutableStateOf(false) }

    // Date/time picker state
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var pickedYear     by remember { mutableStateOf(0) }
    var pickedMonth    by remember { mutableStateOf(0) }
    var pickedDay      by remember { mutableStateOf(0) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )
    val timePickerState = rememberTimePickerState(
        initialHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
        initialMinute = Calendar.getInstance().get(Calendar.MINUTE),
        is24Hour = true
    )

    val saved      by vm.saved.collectAsState()
    val loading    by vm.loading.collectAsState()
    val error      by vm.error.collectAsState()
    val categories by vm.categories.collectAsState()
    val existingTask by vm.task.collectAsState()

    // Load existing task when editing, then populate fields
    LaunchedEffect(taskId) {
        if (taskId != null) vm.loadTask(taskId)
    }
    LaunchedEffect(existingTask) {
        existingTask?.let { t ->
            title       = t.title
            description = t.description ?: ""
            priority    = t.priority
            categoryId  = t.categoryId
            dueDate     = t.dueDate?.removeSuffix("Z")?.removeSuffix(".000Z")?.take(19)
        }
    }

    LaunchedEffect(saved) { if (saved) navController.popBackStack() }

    // Date picker dialog
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val cal = Calendar.getInstance().apply { timeInMillis = millis }
                        pickedYear  = cal.get(Calendar.YEAR)
                        pickedMonth = cal.get(Calendar.MONTH) + 1
                        pickedDay   = cal.get(Calendar.DAY_OF_MONTH)
                    }
                    showDatePicker = false
                    showTimePicker = true
                }) { Text("Next") }
            },
            dismissButton = { TextButton({ showDatePicker = false }) { Text("Cancel") } }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Time picker dialog
    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Pick Time") },
            text = {
                Box(Modifier.fillMaxWidth(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val h  = timePickerState.hour.toString().padStart(2, '0')
                    val m  = timePickerState.minute.toString().padStart(2, '0')
                    val mo = pickedMonth.toString().padStart(2, '0')
                    val d  = pickedDay.toString().padStart(2, '0')
                    dueDate = "$pickedYear-$mo-${d}T$h:$m:00"
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton({ showTimePicker = false }) { Text("Cancel") } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (taskId == null) "New Task" else "Edit Task") },
                navigationIcon = { IconButton({ navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {

            OutlinedTextField(value = title, onValueChange = { title = it },
                label = { Text("Title *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

            OutlinedTextField(value = description, onValueChange = { description = it },
                label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 3)

            Text("Priority", style = MaterialTheme.typography.labelMedium, color = SecondaryText)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                Priority.values().forEachIndexed { i, p ->
                    val color = when (p) { Priority.HIGH -> HighPriority; Priority.MEDIUM -> MediumPriority; Priority.LOW -> LowPriority }
                    SegmentedButton(selected = priority == p, onClick = { priority = p },
                        shape = SegmentedButtonDefaults.itemShape(i, Priority.values().size),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = color.copy(0.15f), activeContentColor = color)) {
                        Text(p.name)
                    }
                }
            }

            ExposedDropdownMenuBox(expanded = showCatMenu, onExpandedChange = { showCatMenu = it }) {
                OutlinedTextField(
                    value = categories.find { it.id == categoryId }?.name ?: "None",
                    onValueChange = {}, readOnly = true,
                    label = { Text("Category") }, modifier = Modifier.menuAnchor().fillMaxWidth(),
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(showCatMenu) }
                )
                ExposedDropdownMenu(expanded = showCatMenu, onDismissRequest = { showCatMenu = false }) {
                    DropdownMenuItem(text = { Text("None") }, onClick = { categoryId = null; showCatMenu = false })
                    categories.forEach { cat ->
                        DropdownMenuItem(text = { Text(cat.name) }, onClick = { categoryId = cat.id; showCatMenu = false })
                    }
                }
            }

            // Due date field — opens calendar on tap
            OutlinedTextField(
                value = dueDate?.replace("T", "  ") ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Due Date") },
                placeholder = { Text("Tap to pick date & time") },
                trailingIcon = {
                    Row {
                        Icon(Icons.Default.CalendarToday, null,
                            modifier = Modifier.clickable { showDatePicker = true }.padding(8.dp),
                            tint = Primary)
                        if (dueDate != null) {
                            Icon(Icons.Default.Close, null,
                                modifier = Modifier.clickable { dueDate = null }.padding(8.dp),
                                tint = SecondaryText)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true }
            )

            if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

            Button(onClick = { vm.save(taskId, title, description, priority, categoryId, dueDate?.let { "${it}Z" }, reminders) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = !loading,
                colors = ButtonDefaults.buttonColors(containerColor = Primary)) {
                if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                else Text("Save Task")
            }
        }
    }
}
