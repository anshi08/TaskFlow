package com.taskmanager.app.data.remote.api

import com.taskmanager.app.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface AuthApiService {
    @POST("api/auth/register") suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<AuthResponse>>
    @POST("api/auth/login")    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<AuthResponse>>
    @POST("api/auth/refresh")  suspend fun refresh(@Body body: RefreshRequest): Response<ApiResponse<TokenResponse>>
    @POST("api/auth/logout")   suspend fun logout(@Body body: RefreshRequest): Response<ApiResponse<Nothing>>
    @PUT("api/auth/fcm-token") suspend fun updateFcmToken(@Body body: FcmTokenRequest): Response<ApiResponse<Nothing>>
}

interface TaskApiService {
    @GET("api/tasks")              suspend fun getTasks(@QueryMap params: Map<String, String>): Response<PagedResponse<TaskDto>>
    @GET("api/tasks/today")        suspend fun getToday(): Response<ApiResponse<List<TaskDto>>>
    @GET("api/tasks/overdue")      suspend fun getOverdue(): Response<ApiResponse<List<TaskDto>>>
    @GET("api/tasks/{id}")         suspend fun getTask(@Path("id") id: String): Response<ApiResponse<TaskDto>>
    @POST("api/tasks")             suspend fun createTask(@Body body: CreateTaskRequest): Response<ApiResponse<TaskDto>>
    @PUT("api/tasks/{id}")         suspend fun updateTask(@Path("id") id: String, @Body body: CreateTaskRequest): Response<ApiResponse<TaskDto>>
    @PATCH("api/tasks/{id}/status")suspend fun patchStatus(@Path("id") id: String, @Body body: PatchStatusRequest): Response<ApiResponse<TaskDto>>
    @DELETE("api/tasks/{id}")      suspend fun deleteTask(@Path("id") id: String): Response<ApiResponse<Nothing>>
}

interface CategoryApiService {
    @GET("api/categories")       suspend fun getCategories(): Response<ApiResponse<List<CategoryDto>>>
    @POST("api/categories")      suspend fun createCategory(@Body body: CreateCategoryRequest): Response<ApiResponse<CategoryDto>>
    @PUT("api/categories/{id}")  suspend fun updateCategory(@Path("id") id: String, @Body body: CreateCategoryRequest): Response<ApiResponse<CategoryDto>>
    @DELETE("api/categories/{id}")suspend fun deleteCategory(@Path("id") id: String): Response<ApiResponse<Nothing>>
}

interface ReminderApiService {
    @GET("api/reminders")       suspend fun getReminders(@Query("taskId") taskId: String): Response<ApiResponse<List<ReminderDto>>>
    @POST("api/reminders")      suspend fun createReminder(@Body body: CreateReminderRequest): Response<ApiResponse<ReminderDto>>
    @DELETE("api/reminders/{id}")suspend fun deleteReminder(@Path("id") id: String): Response<ApiResponse<Nothing>>
}
