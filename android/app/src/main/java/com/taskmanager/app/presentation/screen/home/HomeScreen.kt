package com.taskmanager.app.presentation.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.taskmanager.app.presentation.components.EmptyState
import com.taskmanager.app.presentation.components.LoadingOverlay
import com.taskmanager.app.presentation.components.TaskCard
import com.taskmanager.app.presentation.navigation.Screen
import com.taskmanager.app.presentation.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(navController: NavController, vm: HomeViewModel = hiltViewModel()) {
    val today    by vm.todayTasks.collectAsState()
    val overdue  by vm.overdueTasks.collectAsState()
    val upcoming by vm.upcomingTasks.collectAsState()
    val user     by vm.user.collectAsState()
    val loading  by vm.loading.collectAsState()

    val currentEntry by navController.currentBackStackEntryAsState()
    LaunchedEffect(currentEntry) {
        if (currentEntry?.destination?.route == Screen.Home.route) {
            vm.load()
        }
    }

    val dateStr  = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date())
    val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 0..11 -> "Good morning"; in 12..17 -> "Good afternoon"; else -> "Good evening"
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize()) {
            item {
                Box(Modifier.fillMaxWidth().background(Primary).statusBarsPadding().padding(20.dp)) {
                    Column {
                        Text("$greeting, ${user?.fullName?.split(" ")?.first() ?: "there"} 👋",
                            color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(dateStr, color = Color.White.copy(0.8f), fontSize = 12.sp)
                    }
                }
            }
            item {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryCard("Total Tasks", upcoming.size.toString(), PrimaryLight, Primary, Modifier.weight(1f))
                    SummaryCard("Overdue", overdue.size.toString(),
                        Color(0xFFFFEBEE),
                        if (overdue.isEmpty()) SecondaryText else HighPriority,
                        Modifier.weight(1f))
                }
            }
            if (today.isNotEmpty()) {
                item { SectionHeader("Due Today") }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(today, key = { it.id }) { task ->
                            Box(Modifier.width(260.dp)) {
                                TaskCard(task) { navController.navigate(Screen.TaskDetail.route(task.id)) }
                            }
                        }
                    }
                }
            }
            if (upcoming.isNotEmpty()) {
                item { SectionHeader("All Tasks") }
                items(upcoming, key = { it.id }) { task ->
                    Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        TaskCard(task) { navController.navigate(Screen.TaskDetail.route(task.id)) }
                    }
                }
            }
            if (!loading && today.isEmpty() && upcoming.isEmpty()) {
                item { EmptyState("No tasks yet — tap Tasks to add one") }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }

        if (loading) LoadingOverlay()
    }
}

@Composable
private fun SummaryCard(label: String, value: String, bg: Color, valueColor: Color, modifier: Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = bg), shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(label, fontSize = 11.sp, color = SecondaryText)
            Spacer(Modifier.height(4.dp))
            Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = valueColor)
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp))
}
