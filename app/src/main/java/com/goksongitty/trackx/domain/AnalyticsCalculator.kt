package com.goksongitty.trackx.domain

import com.goksongitty.trackx.domain.model.Category
import com.goksongitty.trackx.domain.model.Expense
import java.time.Instant
import java.time.ZoneId
import java.time.YearMonth
import java.time.temporal.WeekFields
import java.util.Locale

object AnalyticsCalculator {
    fun dailyRange(timestampMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): Pair<Long, Long> {
        val date = Instant.ofEpochMilli(timestampMillis).atZone(zoneId).toLocalDate()
        val start = date.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val end = date.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
        return start to end
    }

    fun weeklyRange(timestampMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): Pair<Long, Long> {
        val date = Instant.ofEpochMilli(timestampMillis).atZone(zoneId).toLocalDate()
        val monday = date.with(WeekFields.of(Locale.UK).dayOfWeek(), 1)
        val start = monday.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val end = monday.plusDays(7).atStartOfDay(zoneId).toInstant().toEpochMilli()
        return start to end
    }

    fun monthlyRange(timestampMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): Pair<Long, Long> {
        val date = Instant.ofEpochMilli(timestampMillis).atZone(zoneId).toLocalDate()
        val month = YearMonth.of(date.year, date.month)
        val start = month.atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
        val end = month.plusMonths(1).atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
        return start to end
    }

    fun previousMonthlyRange(timestampMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): Pair<Long, Long> {
        val date = Instant.ofEpochMilli(timestampMillis).atZone(zoneId).toLocalDate()
        val previous = YearMonth.of(date.year, date.month).minusMonths(1)
        val start = previous.atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
        val end = previous.plusMonths(1).atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
        return start to end
    }

    fun totalInRange(expenses: List<Expense>, startMillis: Long, endMillis: Long): Long =
        expenses.asSequence()
            .filter { it.occurredAt >= startMillis && it.occurredAt < endMillis }
            .sumOf { it.amountMinor }

    fun categoryBreakdown(
        expenses: List<Expense>,
        categories: List<Category>,
        startMillis: Long,
        endMillis: Long,
    ): List<CategorySpend> {
        val relevant = expenses.filter { it.occurredAt >= startMillis && it.occurredAt < endMillis }
        val total = relevant.sumOf { it.amountMinor }
        return relevant.groupBy { it.categoryId }
            .map { (categoryId, items) ->
                val amount = items.sumOf { it.amountMinor }
                val categoryName = categories.firstOrNull { it.id == categoryId }?.name ?: "Uncategorised"
                val percentage = if (total == 0L) 0.0 else amount.toDouble() * 100.0 / total.toDouble()
                CategorySpend(categoryId, categoryName, amount, percentage)
            }
            .sortedByDescending { it.amountMinor }
    }

    fun monthComparison(expenses: List<Expense>, timestampMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): MonthComparison {
        val (currentStart, currentEnd) = monthlyRange(timestampMillis, zoneId)
        val (previousStart, previousEnd) = previousMonthlyRange(timestampMillis, zoneId)
        val current = totalInRange(expenses, currentStart, currentEnd)
        val previous = totalInRange(expenses, previousStart, previousEnd)
        val change = current - previous
        val changePercent = if (previous == 0L) null else change.toDouble() * 100.0 / previous.toDouble()
        return MonthComparison(current, previous, change, changePercent)
    }

    fun filterExpenses(
        expenses: List<Expense>,
        searchQuery: String,
        selectedCategoryId: Long?,
        preset: DateFilterPreset,
        timestampMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): List<Expense> {
        val range = when (preset) {
            DateFilterPreset.ALL -> null
            DateFilterPreset.TODAY -> dailyRange(timestampMillis, zoneId)
            DateFilterPreset.THIS_WEEK -> weeklyRange(timestampMillis, zoneId)
            DateFilterPreset.THIS_MONTH -> monthlyRange(timestampMillis, zoneId)
        }
        val query = searchQuery.trim().lowercase(Locale.ROOT)
        return expenses.filter { expense ->
            val inCategory = selectedCategoryId == null || expense.categoryId == selectedCategoryId
            val inDate = range == null || (expense.occurredAt >= range.first && expense.occurredAt < range.second)
            val matchesSearch = query.isEmpty() ||
                expense.merchantName?.lowercase(Locale.ROOT)?.contains(query) == true ||
                expense.note?.lowercase(Locale.ROOT)?.contains(query) == true
            inCategory && inDate && matchesSearch
        }
    }
}
