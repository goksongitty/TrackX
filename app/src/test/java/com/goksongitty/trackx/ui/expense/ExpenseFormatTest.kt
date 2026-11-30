package com.goksongitty.trackx.ui.expense

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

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
    fun formatsMinorUnitsWithTwoDecimals() {
        assertEquals("12.50", ExpenseFormat.formatAmountMinor(1250))
    }

    @Test
    fun rejectsInvalidDate() {
        assertNull(ExpenseFormat.parseDate("29-11-2026"))
    }
}
