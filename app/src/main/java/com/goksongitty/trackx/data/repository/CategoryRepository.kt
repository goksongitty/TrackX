package com.goksongitty.trackx.data.repository

import com.goksongitty.trackx.domain.model.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeCategories(): Flow<List<Category>>

    suspend fun addCategory(category: Category): RepositoryResult<Category>

    suspend fun updateCategory(category: Category): RepositoryResult<Category>

    suspend fun archiveCategory(categoryId: Long): RepositoryResult<Unit>

    suspend fun deleteCategory(categoryId: Long): RepositoryResult<Unit>
}
