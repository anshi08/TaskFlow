package com.taskmanager.app.presentation.screen.category

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.taskmanager.app.domain.model.Category
import com.taskmanager.app.presentation.components.EmptyState
import com.taskmanager.app.presentation.components.LoadingOverlay
import com.taskmanager.app.presentation.theme.Primary

private val presetColors = listOf(
    "#1976D2", "#D32F2F", "#388E3C", "#F57C00",
    "#7B1FA2", "#0097A7", "#5D4037", "#455A64"
)

@Composable
fun CategoryScreen(vm: CategoryViewModel = hiltViewModel()) {
    val categories by vm.categories.collectAsState()
    val loading    by vm.loading.collectAsState()
    val showDialog by vm.showDialog.collectAsState()
    val error      by vm.error.collectAsState()

    if (showDialog) {
        NewCategoryDialog(
            onDismiss = vm::closeDialog,
            onCreate  = { name, color -> vm.create(name, color) }
        )
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Categories") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = vm::openDialog, containerColor = Primary) {
                Icon(Icons.Default.Add, "New Category")
            }
        }
    ) { padding ->
        when {
            loading -> LoadingOverlay()
            categories.isEmpty() -> EmptyState("No categories yet — tap + to create one")
            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(categories, key = { it.id }) { cat ->
                    CategoryCard(cat, onDelete = { vm.delete(cat.id) })
                }
            }
        }
        error?.let {
            Snackbar(modifier = Modifier.padding(16.dp)) { Text(it) }
        }
    }
}

@Composable
private fun CategoryCard(cat: Category, onDelete: () -> Unit) {
    val color = runCatching { Color(android.graphics.Color.parseColor(cat.colorHex)) }
        .getOrDefault(Primary)
    var showConfirm by remember { mutableStateOf(false) }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("Delete Category") },
            text  = { Text("Delete \"${cat.name}\"? Tasks in this category will be uncategorized.") },
            confirmButton = {
                TextButton(onClick = { onDelete(); showConfirm = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                    Text("Delete")
                }
            },
            dismissButton = { TextButton({ showConfirm = false }) { Text("Cancel") } }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()) {
                Box(Modifier.size(14.dp).clip(CircleShape).background(color))
                IconButton(onClick = { showConfirm = true }, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Delete, null,
                        tint = MaterialTheme.colorScheme.onSurface.copy(0.4f),
                        modifier = Modifier.size(16.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(cat.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            cat.taskCount?.let { count ->
                Spacer(Modifier.height(4.dp))
                Text("$count task${if (count != 1) "s" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(0.55f))
            }
        }
    }
}

@Composable
private fun NewCategoryDialog(onDismiss: () -> Unit, onCreate: (String, String) -> Unit) {
    var name     by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(presetColors.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Category") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Name") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Color", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    presetColors.forEach { hex ->
                        val c = runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(Primary)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(c)
                                .then(if (selected == hex) Modifier.border(2.dp, Color.Black, CircleShape) else Modifier)
                                .clickable { selected = hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onCreate(name, selected) }) { Text("Create") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
