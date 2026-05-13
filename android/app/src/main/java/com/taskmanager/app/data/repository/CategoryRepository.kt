package com.taskmanager.app.data.repository

import com.taskmanager.app.data.remote.api.CategoryApiService
import com.taskmanager.app.data.remote.dto.CreateCategoryRequest
import com.taskmanager.app.domain.model.Category
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepository @Inject constructor(private val api: CategoryApiService) {

    suspend fun getCategories(): Result<List<Category>> = runCatching {
        api.getCategories().body()?.data?.map { it.toDomain() } ?: emptyList()
    }

    suspend fun createCategory(name: String, colorHex: String): Result<Category> = runCatching {
        api.createCategory(CreateCategoryRequest(name, colorHex)).body()?.data?.toDomain()
            ?: error("Failed to create category")
    }

    suspend fun updateCategory(id: String, name: String, colorHex: String): Result<Category> = runCatching {
        api.updateCategory(id, CreateCategoryRequest(name, colorHex)).body()?.data?.toDomain()
            ?: error("Failed to update category")
    }

    suspend fun deleteCategory(id: String): Result<Unit> = runCatching {
        api.deleteCategory(id)
    }
}
