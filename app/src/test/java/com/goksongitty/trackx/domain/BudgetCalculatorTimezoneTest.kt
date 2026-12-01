package com.goksongitty.trackx.domain

import com.goksongitty.trackx.domain.model.Expense
import com.goksongitty.trackx.domain.model.ExpenseSource
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class BudgetCalculatorTimezoneTest {
    @Test
    fun asiaKolkataMonthBoundaryStartsAtLocalMidnight() {
        val zone = ZoneId.of("Asia/Kolkata")
        val timestamp = Instant.parse("2026-02-15T10:00:00Z").toEpochMilli()
        val start = BudgetCalculator.monthStart(timestamp, zone)
        val end = BudgetCalculator.monthEnd(start, zone)
        assertEquals(
            Instant.parse("2026-02-01T00:00:00Z").toEpochMilli(),
            start,
        )
        assertEquals(
            Instant.parse("2026-02-28T18:30:00Z").toEpochMilli(),
            end,
        )
    }

    @Test
    fun leapMonthBoundaryAndCategorySpendingInKolkata() {
        val zone = ZoneId.of("Asia/Kolkata")
        val timestamp = Instant.parse("2024-02-15T10:00:00Z").toEpochMilli()
        val start = BudgetCalculator.monthStart(timestamp, zone)
        val end = BudgetCalculator.monthEnd(start, zone)
        val expenses = listOf(
            Expense(amountMinor = 100, currencyCode = "INR", occurredAt = Instant.parse("2024-01-31T18:29:59Z").toEpochMilli(), categoryId = 1, sourceType = ExpenseSource.MANUAL, createdAt = 1, updatedAt = 1),
            Expense(amountMinor = 250, currencyCode = "INR", occurredAt = Instant.parse("2024-02-29T10:00:00Z").toEpochMilli(), categoryId = 1, sourceType = ExpenseSource.MANUAL, createdAt = 1, updatedAt = 1),
        )
        assertEquals(250L, BudgetCalculator.calculateSpent(expenses, start, 1, zone))
        assertEquals(Instant.parse("2024-02-29T18:30:00Z").toEpochMilli(), end)
    }
}
