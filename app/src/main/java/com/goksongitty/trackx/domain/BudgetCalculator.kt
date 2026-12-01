package com.goksongitty.trackx.domain

import com.goksongitty.trackx.domain.model.Budget
import com.goksongitty.trackx.domain.model.BudgetSummary
import com.goksongitty.trackx.domain.model.Expense
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.YearMonth

object BudgetCalculator {
    fun monthStart(
        timestampMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Long {
        val month = Instant.ofEpochMilli(timestampMillis).atZone(zoneId).toLocalDate()
            .let(YearMonth::from)
        return month.atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
    }

    fun monthEnd(
        periodStartMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Long =
        Instant.ofEpochMilli(periodStartMillis).atZone(ZoneOffset.UTC).toLocalDate()
            .let { YearMonth.from(it).plusMonths(1).atDay(1) }
            .let { it.atStartOfDay(zoneId).toInstant().toEpochMilli() }

    fun getMonthRange(
        timestampMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Pair<Long, Long> {
        val month = Instant.ofEpochMilli(timestampMillis).atZone(zoneId).toLocalDate()
            .let(YearMonth::from)
        return localMonthRange(month, zoneId)
    }

    fun calculateSpent(
        expenses: List<Expense>,
        periodStartMillis: Long,
        categoryId: Long? = null,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Long {
        val month = Instant.ofEpochMilli(periodStartMillis)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
            .let(YearMonth::from)
        val (start, end) = localMonthRange(month, zoneId)
        return expenses
            .asSequence()
            .filter { it.occurredAt >= start && it.occurredAt < end }
            .filter { categoryId == null || it.categoryId == categoryId }
            .sumOf { it.amountMinor }
    }

    private fun localMonthRange(month: YearMonth, zoneId: ZoneId): Pair<Long, Long> {
        val start = month.atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
        val end = month.plusMonths(1).atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
        return start to end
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
