package com.goksongitty.trackx.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.goksongitty.trackx.domain.model.BudgetPeriodType

@Entity(
    tableName = "budgets",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT,
            onUpdate = ForeignKey.CASCADE,
        )
    ],
    indices = [
        Index(value = ["periodStart", "categoryId"], unique = true),
        Index(value = ["periodStart"]),
        Index(value = ["categoryId"]),
    ],
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val periodType: BudgetPeriodType,
    val periodStart: Long,
    val limitMinor: Long,
    val categoryId: Long?,
    val createdAt: Long,
    val updatedAt: Long,
)
