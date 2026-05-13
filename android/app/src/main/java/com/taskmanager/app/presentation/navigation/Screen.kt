package com.taskmanager.app.presentation.navigation

sealed class Screen(val route: String) {
    object Splash      : Screen("splash")
    object Onboarding  : Screen("onboarding")
    object Login       : Screen("login")
    object Register    : Screen("register")
    object Home        : Screen("home")
    object TaskList    : Screen("task_list")
    object TaskDetail  : Screen("task_detail/{taskId}") {
        fun route(id: String) = "task_detail/$id"
    }
    object TaskForm    : Screen("task_form?taskId={taskId}") {
        fun route(id: String? = null) = if (id != null) "task_form?taskId=$id" else "task_form"
    }
    object Categories  : Screen("categories")
    object Reminders   : Screen("reminders")
    object Profile     : Screen("profile")
    object Settings    : Screen("settings")
}
