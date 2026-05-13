package com.taskmanager.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String?,
    val priority: String,
    val status: String,
    val dueDate: String?,
    val categoryId: String?,
    val categoryName: String?,
    val categoryColorHex: String?,
    val updatedAt: String
)
