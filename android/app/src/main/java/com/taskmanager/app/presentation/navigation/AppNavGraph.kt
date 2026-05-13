package com.taskmanager.app.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.taskmanager.app.presentation.screen.auth.LoginScreen
import com.taskmanager.app.presentation.screen.auth.RegisterScreen
import com.taskmanager.app.presentation.screen.category.CategoryScreen
import com.taskmanager.app.presentation.screen.home.HomeScreen
import com.taskmanager.app.presentation.screen.onboarding.OnboardingScreen
import com.taskmanager.app.presentation.screen.profile.ProfileScreen
import com.taskmanager.app.presentation.screen.reminder.ReminderScreen
import com.taskmanager.app.presentation.screen.settings.SettingsScreen
import com.taskmanager.app.presentation.screen.splash.SplashScreen
import com.taskmanager.app.presentation.screen.taskdetail.TaskDetailScreen
import com.taskmanager.app.presentation.screen.taskform.TaskFormScreen
import com.taskmanager.app.presentation.screen.tasklist.TaskListScreen

private data class BottomNavItem(val screen: Screen, val label: String, val icon: ImageVector)

private val bottomNavItems = listOf(
    BottomNavItem(Screen.Home,       "Home",       Icons.Default.Home),
    BottomNavItem(Screen.TaskList,   "Tasks",      Icons.Default.CheckCircle),
    BottomNavItem(Screen.Categories, "Categories", Icons.Default.Category),
    BottomNavItem(Screen.Profile,    "Profile",    Icons.Default.Person),
)

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStack?.destination?.route

    val showBottomBar = bottomNavItems.any { currentRoute == it.screen.route }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = currentBackStack?.destination?.hierarchy
                            ?.any { it.route == item.screen.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Splash.route)     { SplashScreen(navController) }
            composable(Screen.Onboarding.route) { OnboardingScreen(navController) }
            composable(Screen.Login.route)      { LoginScreen(navController) }
            composable(Screen.Register.route)   { RegisterScreen(navController) }
            composable(Screen.Home.route)       { HomeScreen(navController) }
            composable(Screen.TaskList.route)   { TaskListScreen(navController) }
            composable(Screen.Categories.route) { CategoryScreen() }
            composable(Screen.Profile.route)    { ProfileScreen(navController) }
            composable(Screen.Reminders.route)  { ReminderScreen(navController, taskId = "") }
            composable(Screen.Settings.route)   { SettingsScreen(navController) }
            composable(
                route = Screen.TaskDetail.route,
                arguments = listOf(navArgument("taskId") { type = NavType.StringType })
            ) { TaskDetailScreen(navController, it.arguments?.getString("taskId")!!) }
            composable(
                route = Screen.TaskForm.route,
                arguments = listOf(navArgument("taskId") { type = NavType.StringType; nullable = true; defaultValue = null })
            ) { TaskFormScreen(navController, it.arguments?.getString("taskId")) }
        }
    }
}
