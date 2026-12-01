package com.goksongitty.trackx.ui.expense

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

object ExpenseFormat {
    private val dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy")
    private val inputDateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val amountPattern = Regex("""\d+(?:\.\d{1,2})?""")

    fun parseAmountMinor(text: String): Long? {
        val trimmed = text.trim()
        if (!amountPattern.matches(trimmed)) return null
        return try {
            val amount = BigDecimal(trimmed)
            if (amount.signum() <= 0) return null
            amount.setScale(2, RoundingMode.UNNECESSARY)
                .movePointRight(2)
                .longValueExact()
        } catch (_: NumberFormatException) {
            null
        } catch (_: ArithmeticException) {
            null
        }
    }

    fun formatAmountMinor(amountMinor: Long): String =
        BigDecimal.valueOf(amountMinor)
            .movePointLeft(2)
            .setScale(2)
            .toPlainString()

    fun parseDate(text: String, zoneId: ZoneId = ZoneId.systemDefault()): Long? =
        try {
            LocalDate.parse(text.trim(), inputDateFormatter)
                .atStartOfDay(zoneId)
                .toInstant()
                .toEpochMilli()
        } catch (_: Exception) {
            null
        }

    fun datePickerMillis(text: String): Long? =
        try {
            LocalDate.parse(text.trim(), inputDateFormatter)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        } catch (_: Exception) {
            null
        }

    fun formatDateFromPickerMillis(epochMillis: Long): String =
        Instant.ofEpochMilli(epochMillis)
            .atZone(ZoneOffset.UTC)
            .format(inputDateFormatter)

    fun formatDate(epochMillis: Long): String =
        Instant.ofEpochMilli(epochMillis)
            .atZone(ZoneId.systemDefault())
            .format(dateFormatter)

    fun formatDateForInput(epochMillis: Long): String =
        Instant.ofEpochMilli(epochMillis)
            .atZone(ZoneId.systemDefault())
            .format(inputDateFormatter)

    fun todayForInput(): String =
        LocalDate.now(ZoneId.systemDefault()).format(inputDateFormatter)
}
