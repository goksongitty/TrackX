package com.goksongitty.trackx.domain.model

enum class BudgetPeriodType {
    MONTHLY,
}

data class Budget(
    val id: Long = 0,
    val periodType: BudgetPeriodType = BudgetPeriodType.MONTHLY,
    val periodStart: Long,
    val limitMinor: Long,
    val categoryId: Long? = null,
    val createdAt: Long,
    val updatedAt: Long,
)

data class BudgetSummary(
    val budget: Budget?,
    val spentMinor: Long,
    val limitMinor: Long?,
    val remainingMinor: Long?,
    val progressPercent: Int?,
)
