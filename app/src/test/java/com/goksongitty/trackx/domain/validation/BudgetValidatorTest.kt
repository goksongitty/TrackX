package com.goksongitty.trackx.domain.validation

import com.goksongitty.trackx.domain.model.Budget
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetValidatorTest {
    @Test
    fun rejectsMissingMonthAndNonPositiveLimit() {
        val invalidMonth = Budget(periodStart = 0, limitMinor = 100, createdAt = 1, updatedAt = 1)
        assertTrue(BudgetValidator.validate(invalidMonth) is ValidationResult.Error)

        val invalidLimit = Budget(periodStart = 1, limitMinor = 0, createdAt = 1, updatedAt = 1)
        assertTrue(BudgetValidator.validate(invalidLimit) is ValidationResult.Error)
    }

    @Test
    fun acceptsValidOverallAndCategoryBudgets() {
        val overall = Budget(periodStart = 1, limitMinor = 100, createdAt = 1, updatedAt = 1)
        assertTrue(BudgetValidator.validate(overall) is ValidationResult.Valid)

        val category = overall.copy(categoryId = 7)
        assertTrue(BudgetValidator.validate(category) is ValidationResult.Valid)
    }
}
