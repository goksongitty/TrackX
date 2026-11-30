package com.goksongitty.trackx.data.repository

import com.goksongitty.trackx.data.local.entity.CategoryEntity
import com.goksongitty.trackx.data.local.entity.BudgetEntity
import com.goksongitty.trackx.data.local.entity.ExpenseEntity
import com.goksongitty.trackx.domain.model.Budget
import com.goksongitty.trackx.domain.model.Category
import com.goksongitty.trackx.domain.model.Expense

internal fun CategoryEntity.toDomain(): Category =
    Category(
        id = id,
        name = name,
        iconKey = iconKey,
        isArchived = isArchived,
        createdAt = createdAt,
    )

internal fun Category.toEntity(): CategoryEntity =
    CategoryEntity(
        id = id,
        name = name.trim(),
        iconKey = iconKey?.trim()?.ifEmpty { null },
        isArchived = isArchived,
        createdAt = createdAt,
    )

internal fun ExpenseEntity.toDomain(): Expense =
    Expense(
        id = id,
        amountMinor = amountMinor,
        currencyCode = currencyCode,
        occurredAt = occurredAt,
        categoryId = categoryId,
        merchantName = merchantName,
        note = note,
        sourceType = sourceType,
        detectionId = detectionId,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

internal fun Expense.toEntity(): ExpenseEntity =
    ExpenseEntity(
        id = id,
        amountMinor = amountMinor,
        currencyCode = currencyCode,
        occurredAt = occurredAt,
        categoryId = categoryId,
        merchantName = merchantName?.trim()?.ifEmpty { null },
        note = note?.trim()?.ifEmpty { null },
        sourceType = sourceType,
        detectionId = detectionId,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

internal fun BudgetEntity.toDomain(): Budget =
    Budget(
        id = id,
        periodType = periodType,
        periodStart = periodStart,
        limitMinor = limitMinor,
        categoryId = categoryId,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

internal fun Budget.toEntity(): BudgetEntity =
    BudgetEntity(
        id = id,
        periodType = periodType,
        periodStart = periodStart,
        limitMinor = limitMinor,
        categoryId = categoryId,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
