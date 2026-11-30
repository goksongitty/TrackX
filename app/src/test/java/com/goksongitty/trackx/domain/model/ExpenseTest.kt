package com.goksongitty.trackx.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExpenseTest {
    @Test
    fun expenseStoresMinorUnitsAndOptionalDetails() {
        val expense = Expense(
            amountMinor = 1250,
            currencyCode = "INR",
            occurredAt = 1_735_689_600_000,
            categoryId = 7,
            merchantName = "Canteen",
            note = "Lunch",
            createdAt = 1_735_689_600_000,
            updatedAt = 1_735_689_600_000,
        )

        assertEquals(1250L, expense.amountMinor)
        assertEquals("INR", expense.currencyCode)
        assertEquals(7L, expense.categoryId)
        assertEquals(ExpenseSource.MANUAL, expense.sourceType)
        assertNull(expense.detectionId)
    }

    @Test
    fun categoryDefaultsToActiveAndUsesNoIcon() {
        val category = Category(
            name = "Food",
            createdAt = 1_735_689_600_000,
        )

        assertEquals(0L, category.id)
        assertEquals("Food", category.name)
        assertNull(category.iconKey)
        assertEquals(false, category.isArchived)
    }
}
