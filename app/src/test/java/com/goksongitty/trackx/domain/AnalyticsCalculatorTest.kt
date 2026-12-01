package com.goksongitty.trackx.domain

import com.goksongitty.trackx.domain.model.Category
import com.goksongitty.trackx.domain.model.Expense
import com.goksongitty.trackx.domain.model.ExpenseSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class AnalyticsCalculatorTest {
    private val kolkata = ZoneId.of("Asia/Kolkata")
    private val timestamp = Instant.parse("2026-01-15T10:00:00Z").toEpochMilli()

    @Test
    fun dailyWeeklyAndMonthlyTotals() {
        val expenses = listOf(
            expense(Instant.parse("2026-01-15T04:00:00Z").toEpochMilli(), 100),
            expense(Instant.parse("2026-01-12T10:00:00Z").toEpochMilli(), 200),
            expense(Instant.parse("2026-02-01T10:00:00Z").toEpochMilli(), 300),
        )
        val daily = AnalyticsCalculator.dailyRange(timestamp, kolkata)
        val weekly = AnalyticsCalculator.weeklyRange(timestamp, kolkata)
        val monthly = AnalyticsCalculator.monthlyRange(timestamp, kolkata)
        assertEquals(100L, AnalyticsCalculator.totalInRange(expenses, daily.first, daily.second))
        assertEquals(300L, AnalyticsCalculator.totalInRange(expenses, weekly.first, weekly.second))
        assertEquals(300L, AnalyticsCalculator.totalInRange(expenses, monthly.first, monthly.second))
    }

    @Test
    fun categoryBreakdownAndPercentages() {
        val categories = listOf(Category(id = 1, name = "Food", createdAt = 1))
        val month = AnalyticsCalculator.monthlyRange(timestamp, kolkata)
        val expenses = listOf(
            expense(Instant.parse("2026-01-10T10:00:00Z").toEpochMilli(), 100, 1),
            expense(Instant.parse("2026-01-11T10:00:00Z").toEpochMilli(), 300, 2),
        )
        val breakdown = AnalyticsCalculator.categoryBreakdown(expenses, categories, month.first, month.second)
        assertEquals(2, breakdown.size)
        assertEquals(75.0, breakdown.first().percentage, 0.01)
    }

    @Test
    fun monthComparisonHandlesZeroPreviousMonth() {
        val current = listOf(expense(Instant.parse("2026-01-10T10:00:00Z").toEpochMilli(), 500))
        val comparison = AnalyticsCalculator.monthComparison(current, timestamp, kolkata)
        assertEquals(500L, comparison.currentMonthMinor)
        assertEquals(0L, comparison.previousMonthMinor)
        assertNull(comparison.changePercent)
    }

    @Test
    fun emptyDataAndCombinedFilters() {
        val month = AnalyticsCalculator.monthlyRange(timestamp, kolkata)
        assertEquals(0L, AnalyticsCalculator.totalInRange(emptyList(), month.first, month.second))

        val expenses = listOf(
            Expense(id = 1, amountMinor = 100, currencyCode = "INR", occurredAt = Instant.parse("2026-01-15T09:00:00Z").toEpochMilli(), categoryId = 1, merchantName = "Canteen", note = "Lunch", createdAt = 1, updatedAt = 1),
            Expense(id = 2, amountMinor = 200, currencyCode = "INR", occurredAt = Instant.parse("2026-01-15T10:00:00Z").toEpochMilli(), categoryId = 2, merchantName = "Cafe", note = "Coffee", createdAt = 1, updatedAt = 1),
        )
        val filtered = AnalyticsCalculator.filterExpenses(
            expenses,
            "cante",
            1,
            DateFilterPreset.THIS_MONTH,
            timestamp,
            kolkata,
        )
        assertEquals(1, filtered.size)
        assertEquals(1L, filtered.single().id)
    }

    private fun expense(timestampMillis: Long, amount: Int, categoryId: Long = 1) = Expense(
        amountMinor = amount.toLong(),
        currencyCode = "INR",
        occurredAt = timestampMillis,
        categoryId = categoryId,
        sourceType = ExpenseSource.MANUAL,
        createdAt = timestampMillis,
        updatedAt = timestampMillis,
    )
}
