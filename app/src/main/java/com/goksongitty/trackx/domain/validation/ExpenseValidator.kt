package com.goksongitty.trackx.domain.validation

import com.goksongitty.trackx.domain.model.Expense
import com.goksongitty.trackx.domain.model.ExpenseSource

object ExpenseValidator {
    private val currencyPattern = Regex("^[A-Z]{3}$")

    fun validate(expense: Expense): ValidationResult {
        if (expense.amountMinor <= 0) {
            return ValidationResult.Error("Amount must be greater than zero.")
        }
        if (!currencyPattern.matches(expense.currencyCode)) {
            return ValidationResult.Error("Currency code must contain exactly three uppercase letters.")
        }
        if (expense.occurredAt <= 0) {
            return ValidationResult.Error("Choose a valid expense date.")
        }
        if (expense.categoryId <= 0) {
            return ValidationResult.Error("Choose a category.")
        }
        if (expense.merchantName != null && expense.merchantName.length > 100) {
            return ValidationResult.Error("Merchant name must be 100 characters or fewer.")
        }
        if (expense.note != null && expense.note.length > 500) {
            return ValidationResult.Error("Note must be 500 characters or fewer.")
        }
        if (expense.sourceType == ExpenseSource.DETECTED && expense.detectionId == null) {
            return ValidationResult.Error("A detected expense must reference its detection.")
        }
        if (expense.sourceType == ExpenseSource.MANUAL && expense.detectionId != null) {
            return ValidationResult.Error("A manual expense cannot reference a detection.")
        }
        return ValidationResult.Valid
    }
}

sealed interface ValidationResult {
    data object Valid : ValidationResult
    data class Error(val message: String) : ValidationResult
}
