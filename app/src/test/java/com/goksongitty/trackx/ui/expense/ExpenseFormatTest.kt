package com.goksongitty.trackx.ui.expense

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

class ExpenseFormatTest {
    @Test
    fun parsesTwoDecimalAmountAsMinorUnits() {
        assertEquals(1250L, ExpenseFormat.parseAmountMinor("12.50"))
    }

    @Test
    fun rejectsAmountWithMoreThanTwoDecimals() {
        assertNull(ExpenseFormat.parseAmountMinor("12.501"))
    }

    @Test
    fun acceptsPlainPositiveCurrencyAmounts() {
        assertEquals(10000L, ExpenseFormat.parseAmountMinor("100"))
        assertEquals(10050L, ExpenseFormat.parseAmountMinor("100.50"))
        assertEquals(75L, ExpenseFormat.parseAmountMinor("0.75"))
    }

    @Test
    fun rejectsNonCurrencyAmountFormats() {
        listOf("1e3", "100abc", "-100", "100.123", "10..50", "0", "0.00")
            .forEach { assertNull("Expected '$it' to be rejected", ExpenseFormat.parseAmountMinor(it)) }
    }

    @Test
    fun formatsMinorUnitsWithTwoDecimals() {
        assertEquals("12.50", ExpenseFormat.formatAmountMinor(1250))
    }

    @Test
    fun rejectsInvalidDate() {
        assertNull(ExpenseFormat.parseDate("29-11-2026"))
    }

    @Test
    fun datePickerUsesUtcCalendarDateAndStoresAtLocalDayStart() {
        val pickerMillis = ExpenseFormat.datePickerMillis("2024-01-01")!!
        assertEquals("2024-01-01", ExpenseFormat.formatDateFromPickerMillis(pickerMillis))
        assertEquals(
            LocalDate.of(2024, 1, 1).atStartOfDay(ZoneId.of("Asia/Kolkata"))
                .toInstant().toEpochMilli(),
            ExpenseFormat.parseDate("2024-01-01", ZoneId.of("Asia/Kolkata")),
        )
        assertEquals(
            LocalDate.of(2024, 1, 1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            pickerMillis,
        )
    }
}
