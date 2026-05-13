package com.taskmanager.app.presentation.screen.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.taskmanager.app.presentation.navigation.Screen
import com.taskmanager.app.presentation.theme.Primary
import com.taskmanager.app.presentation.theme.SecondaryText
import kotlinx.coroutines.launch

private data class OnboardingPage(val emoji: String, val title: String, val desc: String)

private val pages = listOf(
    OnboardingPage("🗂", "Manage Your Tasks",    "Create tasks with priorities, due dates and categories to stay organised."),
    OnboardingPage("🔔", "Smart Reminders",       "Set multiple reminders per task and get notified exactly when you need."),
    OnboardingPage("✅", "Track Your Progress",   "See what's done, what's overdue, and what needs attention today."),
)

@Composable
fun OnboardingScreen(navController: NavController, vm: OnboardingViewModel = hiltViewModel()) {
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().background(Color.White)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.End) {
            if (pagerState.currentPage < pages.size - 1) {
                TextButton(onClick = {
                    scope.launch {
                        vm.markDone()
                        navController.navigate(Screen.Login.route) { popUpTo(Screen.Onboarding.route) { inclusive = true } }
                    }
                }) { Text("Skip", color = SecondaryText) }
            }
        }

        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
            val p = pages[page]
            Column(
                Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(p.emoji, fontSize = 80.sp)
                Spacer(Modifier.height(32.dp))
                Text(p.title, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Text(p.desc, fontSize = 14.sp, color = SecondaryText, textAlign = TextAlign.Center, lineHeight = 22.sp)
            }
        }

        Row(Modifier.padding(bottom = 16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            repeat(pages.size) { i ->
                Box(Modifier.padding(4.dp).size(if (pagerState.currentPage == i) 10.dp else 8.dp)
                    .clip(CircleShape)
                    .background(if (pagerState.currentPage == i) Primary else SecondaryText.copy(alpha = 0.3f)))
            }
        }

        Button(
            onClick = {
                scope.launch {
                    if (pagerState.currentPage < pages.size - 1) pagerState.animateScrollToPage(pagerState.currentPage + 1)
                    else {
                        vm.markDone()
                        navController.navigate(Screen.Login.route) { popUpTo(Screen.Onboarding.route) { inclusive = true } }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp).height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Primary)
        ) {
            Text(if (pagerState.currentPage < pages.size - 1) "Next" else "Get Started", fontSize = 16.sp)
        }
    }
}
