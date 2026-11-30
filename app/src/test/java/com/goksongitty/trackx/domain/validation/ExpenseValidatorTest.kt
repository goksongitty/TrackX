package com.goksongitty.trackx.domain.validation

import com.goksongitty.trackx.domain.model.Expense
import com.goksongitty.trackx.domain.model.ExpenseSource
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpenseValidatorTest {
    private fun validExpense() = Expense(
        amountMinor = 1250,
        currencyCode = "INR",
        occurredAt = 1_735_689_600_000,
        categoryId = 1,
        merchantName = "Canteen",
        note = "Lunch",
        sourceType = ExpenseSource.MANUAL,
        detectionId = null,
        createdAt = 1_735_689_600_000,
        updatedAt = 1_735_689_600_000,
    )

    @Test
    fun validManualExpensePasses() {
        assertTrue(ExpenseValidator.validate(validExpense()) is ValidationResult.Valid)
    }

    @Test
    fun zeroAmountIsRejected() {
        val result = ExpenseValidator.validate(validExpense().copy(amountMinor = 0))
        assertTrue(result is ValidationResult.Error)
    }

    @Test
    fun negativeAmountIsRejected() {
        val result = ExpenseValidator.validate(validExpense().copy(amountMinor = -100))
        assertTrue(result is ValidationResult.Error)
    }

    @Test
    fun invalidCurrencyCodeIsRejected() {
        val result = ExpenseValidator.validate(validExpense().copy(currencyCode = "inr"))
        assertTrue(result is ValidationResult.Error)
    }

    @Test
    fun detectedExpenseRequiresDetectionId() {
        val result = ExpenseValidator.validate(
            validExpense().copy(sourceType = ExpenseSource.DETECTED)
        )
        assertTrue(result is ValidationResult.Error)
    }

    @Test
    fun manualExpenseRejectsDetectionId() {
        val result = ExpenseValidator.validate(
            validExpense().copy(detectionId = 42)
        )
        assertTrue(result is ValidationResult.Error)
    }
}
