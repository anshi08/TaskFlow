package com.taskmanager.app.presentation.screen.tasklist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.taskmanager.app.presentation.components.*
import com.taskmanager.app.presentation.navigation.Screen
import com.taskmanager.app.presentation.theme.Primary

@Composable
fun TaskListScreen(navController: NavController, vm: TaskListViewModel = hiltViewModel()) {
    val tasks   by vm.tasks.collectAsState()
    val loading by vm.loading.collectAsState()
    val filter  by vm.filter.collectAsState()
    val search  by vm.search.collectAsState()

    // Reload whenever this screen comes back into focus
    val currentEntry by navController.currentBackStackEntryAsState()
    LaunchedEffect(currentEntry) {
        if (currentEntry?.destination?.route == Screen.TaskList.route) {
            vm.load()
        }
    }

    val filters = listOf("All", "Today", "High", "Overdue", "Done")

    Scaffold(
        topBar = {
            Column {
                TopAppBar(title = { Text("My Tasks") })
                OutlinedTextField(
                    value = search, onValueChange = vm::setSearch,
                    placeholder = { Text("Search tasks...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    singleLine = true
                )
                LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filters) { f ->
                        FilterChip(selected = filter == f, onClick = { vm.setFilter(f) },
                            label = { Text(f) })
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate(Screen.TaskForm.route()) },
                containerColor = Primary) {
                Icon(Icons.Default.Add, "New Task")
            }
        }
    ) { padding ->
        when {
            loading -> LoadingOverlay()
            tasks.isEmpty() -> EmptyState("No tasks here — tap + to add one")
            else -> LazyColumn(Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tasks, key = { it.id }) { task ->
                    TaskCard(task) { navController.navigate(Screen.TaskDetail.route(task.id)) }
                }
            }
        }
    }
}
