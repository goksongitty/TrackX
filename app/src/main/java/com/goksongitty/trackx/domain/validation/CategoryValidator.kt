package com.goksongitty.trackx.domain.validation

import com.goksongitty.trackx.domain.model.Category

object CategoryValidator {
    fun validate(category: Category): ValidationResult {
        val name = category.name.trim()
        if (name.isEmpty()) {
            return ValidationResult.Error("Category name cannot be empty.")
        }
        if (name.length > 50) {
            return ValidationResult.Error("Category name must be 50 characters or fewer.")
        }
        if (category.createdAt <= 0) {
            return ValidationResult.Error("Category creation time is invalid.")
        }
        return ValidationResult.Valid
    }
}
