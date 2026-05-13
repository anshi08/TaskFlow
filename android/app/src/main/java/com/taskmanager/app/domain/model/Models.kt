package com.taskmanager.app.domain.model

data class User(val id: String, val email: String, val fullName: String)

enum class Priority { LOW, MEDIUM, HIGH }
enum class Status   { PENDING, IN_PROGRESS, COMPLETED }

data class Category(
    val id: String, val userId: String, val name: String,
    val colorHex: String, val icon: String?, val taskCount: Int = 0
)

data class Reminder(
    val id: String, val taskId: String, val userId: String,
    val remindAt: String, val isSent: Boolean
)

data class Task(
    val id: String, val userId: String, val categoryId: String?,
    val title: String, val description: String?,
    val priority: Priority, val status: Status,
    val dueDate: String?, val completedAt: String?,
    val category: Category?, val reminders: List<Reminder>,
    val createdAt: String, val updatedAt: String
)
