package com.goksongitty.trackx.domain.model

enum class ExpenseSource {
    MANUAL,
    DETECTED,
}

data class Expense(
    val id: Long = 0,
    val amountMinor: Long,
    val currencyCode: String,
    val occurredAt: Long,
    val categoryId: Long,
    val merchantName: String? = null,
    val note: String? = null,
    val sourceType: ExpenseSource = ExpenseSource.MANUAL,
    val detectionId: Long? = null,
    val createdAt: Long,
    val updatedAt: Long,
)
