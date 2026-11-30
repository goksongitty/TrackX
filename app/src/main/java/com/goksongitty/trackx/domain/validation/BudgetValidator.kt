package com.goksongitty.trackx.domain.validation

import com.goksongitty.trackx.domain.model.Budget
import com.goksongitty.trackx.domain.model.BudgetPeriodType

object BudgetValidator {
    fun validate(budget: Budget): ValidationResult {
        if (budget.periodType != BudgetPeriodType.MONTHLY) {
            return ValidationResult.Error("Only monthly budgets are supported.")
        }
        if (budget.periodStart <= 0) {
            return ValidationResult.Error("Budget month is invalid.")
        }
        if (budget.limitMinor <= 0) {
            return ValidationResult.Error("Budget limit must be greater than zero.")
        }
        if (budget.categoryId != null && budget.categoryId <= 0) {
            return ValidationResult.Error("The selected category is invalid.")
        }
        if (budget.createdAt <= 0 || budget.updatedAt <= 0) {
            return ValidationResult.Error("Budget timestamps are invalid.")
        }
        return ValidationResult.Valid
    }
}
