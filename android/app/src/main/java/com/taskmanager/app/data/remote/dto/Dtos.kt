package com.taskmanager.app.data.remote.dto

import com.taskmanager.app.domain.model.*

data class ApiResponse<T>(val success: Boolean, val message: String? = null, val data: T? = null)
data class PagedResponse<T>(val success: Boolean, val data: List<T>? = null, val meta: Meta? = null)
data class Meta(val total: Int, val page: Int, val limit: Int)

// Auth
data class RegisterRequest(val fullName: String, val email: String, val password: String)
data class LoginRequest(val email: String, val password: String)
data class RefreshRequest(val refreshToken: String)
data class FcmTokenRequest(val fcmToken: String)
data class AuthResponse(val accessToken: String, val refreshToken: String, val user: UserDto)
data class TokenResponse(val accessToken: String)
data class UserDto(val id: String, val email: String, val fullName: String)

// Task
data class TaskDto(
    val id: String, val userId: String, val categoryId: String?,
    val title: String, val description: String?,
    val priority: String, val status: String,
    val dueDate: String?, val completedAt: String?,
    val category: CategoryDto?, val reminders: List<ReminderDto>,
    val createdAt: String, val updatedAt: String
) {
    fun toDomain() = Task(
        id, userId, categoryId, title, description,
        Priority.valueOf(priority), Status.valueOf(status),
        dueDate, completedAt,
        category?.toDomain(), reminders.map { it.toDomain() },
        createdAt, updatedAt
    )
}

data class CreateTaskRequest(
    val title: String, val description: String? = null,
    val priority: String? = null, val categoryId: String? = null,
    val dueDate: String? = null
)

data class PatchStatusRequest(val status: String)

// Category
data class CategoryDto(
    val id: String, val userId: String, val name: String,
    val colorHex: String, val icon: String?, val taskCount: Int = 0
) {
    fun toDomain() = Category(id, userId, name, colorHex, icon, taskCount)
}

data class CreateCategoryRequest(val name: String, val colorHex: String = "#1976D2", val icon: String? = null)

// Reminder
data class ReminderDto(
    val id: String, val taskId: String, val userId: String,
    val remindAt: String, val isSent: Boolean
) {
    fun toDomain() = Reminder(id, taskId, userId, remindAt, isSent)
}

data class CreateReminderRequest(val taskId: String, val remindAt: String)
