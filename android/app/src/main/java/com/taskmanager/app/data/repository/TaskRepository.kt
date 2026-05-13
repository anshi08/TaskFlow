package com.taskmanager.app.data.repository

import com.taskmanager.app.data.remote.api.TaskApiService
import com.taskmanager.app.data.remote.dto.CreateTaskRequest
import com.taskmanager.app.data.remote.dto.PatchStatusRequest
import com.taskmanager.app.domain.model.Task
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepository @Inject constructor(private val api: TaskApiService) {

    suspend fun getTasks(params: Map<String, String> = emptyMap()): Result<List<Task>> = runCatching {
        api.getTasks(params).body()?.data?.map { it.toDomain() } ?: emptyList()
    }

    suspend fun getTodayTasks(): Result<List<Task>> = runCatching {
        api.getToday().body()?.data?.map { it.toDomain() } ?: emptyList()
    }

    suspend fun getOverdueTasks(): Result<List<Task>> = runCatching {
        api.getOverdue().body()?.data?.map { it.toDomain() } ?: emptyList()
    }

    suspend fun getTaskById(id: String): Result<Task> = runCatching {
        api.getTask(id).body()?.data?.toDomain() ?: error("Task not found")
    }

    suspend fun createTask(request: CreateTaskRequest): Result<Task> = runCatching {
        api.createTask(request).body()?.data?.toDomain() ?: error("Failed to create task")
    }

    suspend fun updateTask(id: String, request: CreateTaskRequest): Result<Task> = runCatching {
        api.updateTask(id, request).body()?.data?.toDomain() ?: error("Failed to update task")
    }

    suspend fun patchStatus(id: String, status: String): Result<Task> = runCatching {
        api.patchStatus(id, PatchStatusRequest(status)).body()?.data?.toDomain() ?: error("Failed to update status")
    }

    suspend fun deleteTask(id: String): Result<Unit> = runCatching {
        api.deleteTask(id)
    }
}
