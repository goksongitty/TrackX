package com.goksongitty.trackx.domain

import com.goksongitty.trackx.domain.model.Category

enum class DateFilterPreset {
    ALL,
    TODAY,
    THIS_WEEK,
    THIS_MONTH,
}

data class CategorySpend(
    val categoryId: Long,
    val categoryName: String,
    val amountMinor: Long,
    val percentage: Double,
)

data class MonthComparison(
    val currentMonthMinor: Long,
    val previousMonthMinor: Long,
    val changeMinor: Long,
    val changePercent: Double?,
)
