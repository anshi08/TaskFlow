package com.taskmanager.app.data.repository

import com.taskmanager.app.data.remote.api.ReminderApiService
import com.taskmanager.app.data.remote.dto.CreateReminderRequest
import com.taskmanager.app.domain.model.Reminder
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderRepository @Inject constructor(private val api: ReminderApiService) {

    suspend fun getReminders(taskId: String): Result<List<Reminder>> = runCatching {
        api.getReminders(taskId).body()?.data?.map { it.toDomain() } ?: emptyList()
    }

    suspend fun createReminder(taskId: String, remindAt: String): Result<Reminder> = runCatching {
        api.createReminder(CreateReminderRequest(taskId, remindAt)).body()?.data?.toDomain()
            ?: error("Failed to create reminder")
    }

    suspend fun deleteReminder(taskId: String, reminderId: String): Result<Unit> = runCatching {
        api.deleteReminder(reminderId)
    }
}
