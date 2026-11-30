package com.goksongitty.trackx.domain

import com.goksongitty.trackx.domain.model.Budget
import com.goksongitty.trackx.domain.model.BudgetPeriodType
import com.goksongitty.trackx.domain.model.Expense
import com.goksongitty.trackx.domain.model.ExpenseSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class BudgetCalculatorTest {
    @Test
    fun handlesMonthLengthsYearTransitionsAndCategoryTotals() {
        val februaryStart = Instant.parse("2024-02-15T12:00:00Z").toEpochMilli()
        val marchStart = Instant.parse("2024-03-15T12:00:00Z").toEpochMilli()
        val normalizedFebruary = BudgetCalculator.monthStart(februaryStart)
        val normalizedMarch = BudgetCalculator.monthStart(marchStart)
        val februaryEnd = BudgetCalculator.monthEnd(februaryStart)
        assertEquals(normalizedMarch, februaryEnd)

        val expenses = listOf(
            expense(februaryStart, 1000, 1),
            expense(Instant.parse("2024-02-20T12:00:00Z").toEpochMilli(), 2500, 1),
            expense(Instant.parse("2024-02-25T12:00:00Z").toEpochMilli(), 700, 2),
            expense(marchStart, 9999, 1),
        )
        assertEquals(3500L, BudgetCalculator.calculateSpent(expenses, februaryStart, 1))
        assertEquals(4200L, BudgetCalculator.calculateSpent(expenses, februaryStart))
        assertEquals(9999L, BudgetCalculator.calculateSpent(expenses, marchStart))
    }

    @Test
    fun missingBudgetIsNotRepresentedAsZeroLimit() {
        val summary = BudgetCalculator.calculate(null, 500)
        assertNull(summary.budget)
        assertNull(summary.limitMinor)
        assertNull(summary.remainingMinor)
        assertEquals(500L, summary.spentMinor)
    }

    @Test
    fun overBudgetReturnsNegativeRemainingAmount() {
        val budget = Budget(
            periodStart = BudgetCalculator.monthStart(1_735_689_600_000),
            limitMinor = 1000,
            createdAt = 1,
            updatedAt = 1,
            periodType = BudgetPeriodType.MONTHLY,
        )
        val summary = BudgetCalculator.calculate(budget, 1250)
        assertEquals(-250L, summary.remainingMinor)
        assertEquals(125, summary.progressPercent)
    }

    private fun expense(timestamp: Long, amount: Int, categoryId: Long) = Expense(
        amountMinor = amount.toLong(),
        currencyCode = "INR",
        occurredAt = timestamp,
        categoryId = categoryId,
        sourceType = ExpenseSource.MANUAL,
        createdAt = timestamp,
        updatedAt = timestamp,
    )
}
