package com.goksongitty.trackx.data.repository

import com.goksongitty.trackx.data.local.dao.CategoryDao
import com.goksongitty.trackx.domain.model.Category
import com.goksongitty.trackx.domain.validation.CategoryValidator
import com.goksongitty.trackx.domain.validation.ValidationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CategoryRepositoryImpl(
    private val categoryDao: CategoryDao,
) : CategoryRepository {
    override fun observeCategories(): Flow<List<Category>> =
        categoryDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun addCategory(category: Category): RepositoryResult<Category> {
        val validation = CategoryValidator.validate(category)
        if (validation is ValidationResult.Error) {
            return RepositoryResult.Error(validation.message)
        }
        return try {
            val id = categoryDao.insert(category.copy(id = 0).toEntity())
            RepositoryResult.Success(category.copy(id = id))
        } catch (_: Exception) {
            RepositoryResult.Error("Category name already exists or could not be saved.")
        }
    }

    override suspend fun updateCategory(category: Category): RepositoryResult<Category> {
        val validation = CategoryValidator.validate(category)
        if (validation is ValidationResult.Error) {
            return RepositoryResult.Error(validation.message)
        }
        if (category.id <= 0) {
            return RepositoryResult.Error("Cannot update a category that has not been saved.")
        }
        if (categoryDao.getById(category.id) == null) {
            return RepositoryResult.Error("The category no longer exists.")
        }
        return try {
            categoryDao.update(category.toEntity())
            RepositoryResult.Success(category)
        } catch (_: Exception) {
            RepositoryResult.Error("Category name already exists or could not be updated.")
        }
    }

    override suspend fun archiveCategory(categoryId: Long): RepositoryResult<Unit> {
        if (categoryId <= 0) {
            return RepositoryResult.Error("Cannot archive an invalid category.")
        }
        val category = categoryDao.getById(categoryId)
            ?: return RepositoryResult.Error("The category no longer exists.")
        return try {
            categoryDao.update(category.copy(isArchived = true))
            RepositoryResult.Success(Unit)
        } catch (_: Exception) {
            RepositoryResult.Error("Could not archive the category.")
        }
    }

    override suspend fun deleteCategory(categoryId: Long): RepositoryResult<Unit> {
        if (categoryId <= 0) return RepositoryResult.Error("Cannot delete an invalid category.")
        if (categoryDao.getById(categoryId) == null) {
            return RepositoryResult.Error("The category no longer exists.")
        }
        if (categoryDao.countExpenses(categoryId) > 0) {
            return RepositoryResult.Error("Archive this category because it has expenses.")
        }
        return try {
            categoryDao.deleteById(categoryId)
            RepositoryResult.Success(Unit)
        } catch (_: Exception) {
            RepositoryResult.Error("Could not delete the category.")
        }
    }
}
