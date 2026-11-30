package com.goksongitty.trackx.domain

import com.goksongitty.trackx.domain.model.Budget
import com.goksongitty.trackx.domain.model.BudgetSummary
import com.goksongitty.trackx.domain.model.Expense
import java.time.Instant
import java.time.ZoneOffset
import java.time.YearMonth

object BudgetCalculator {
    fun monthStart(timestampMillis: Long): Long {
        val date = Instant.ofEpochMilli(timestampMillis).atZone(ZoneOffset.UTC).toLocalDate()
        return YearMonth.of(date.year, date.month).atDay(1)
            .atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
    }

    fun monthEnd(periodStartMillis: Long): Long =
        Instant.ofEpochMilli(periodStartMillis).atZone(ZoneOffset.UTC).toLocalDate()
            .let { YearMonth.from(it).plusMonths(1).atDay(1) }
            .let { it.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli() }

    fun getMonthRange(timestampMillis: Long): Pair<Long, Long> =
        monthStart(timestampMillis).let { it to monthEnd(it) }

    fun calculateSpent(
        expenses: List<Expense>,
        periodStartMillis: Long,
        categoryId: Long? = null,
    ): Long {
        val (start, end) = getMonthRange(periodStartMillis)
        return expenses
            .asSequence()
            .filter { it.occurredAt >= start && it.occurredAt < end }
            .filter { categoryId == null || it.categoryId == categoryId }
            .sumOf { it.amountMinor }
    }

    fun calculateRemaining(limitMinor: Long, spentMinor: Long): Long =
        limitMinor - spentMinor

    fun calculateProgressPercent(limitMinor: Long, spentMinor: Long): Int {
        if (limitMinor <= 0) return 0
        return ((spentMinor.toDouble() / limitMinor.toDouble()) * 100.0)
            .toInt()
            .coerceAtLeast(0)
    }

    fun calculate(budget: Budget?, spentMinor: Long): BudgetSummary =
        BudgetSummary(
            budget = budget,
            spentMinor = spentMinor,
            limitMinor = budget?.limitMinor,
            remainingMinor = budget?.let { calculateRemaining(it.limitMinor, spentMinor) },
            progressPercent = budget?.let { calculateProgressPercent(it.limitMinor, spentMinor) },
        )
}
