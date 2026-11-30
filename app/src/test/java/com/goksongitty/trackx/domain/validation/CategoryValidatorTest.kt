package com.goksongitty.trackx.domain.validation

import com.goksongitty.trackx.domain.model.Category
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryValidatorTest {
    @Test
    fun validCategoryPasses() {
        val result = CategoryValidator.validate(
            Category(name = "Food", createdAt = 1_735_689_600_000)
        )
        assertTrue(result is ValidationResult.Valid)
    }

    @Test
    fun emptyCategoryIsRejected() {
        val result = CategoryValidator.validate(
            Category(name = "   ", createdAt = 1_735_689_600_000)
        )
        assertTrue(result is ValidationResult.Error)
    }

    @Test
    fun longCategoryNameIsRejected() {
        val result = CategoryValidator.validate(
            Category(name = "A".repeat(51), createdAt = 1_735_689_600_000)
        )
        assertTrue(result is ValidationResult.Error)
    }
}
