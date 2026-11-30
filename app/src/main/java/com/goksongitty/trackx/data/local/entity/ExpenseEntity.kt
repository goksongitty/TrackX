package com.goksongitty.trackx.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.goksongitty.trackx.domain.model.ExpenseSource

@Entity(
    tableName = "expenses",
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
        Index(value = ["categoryId"]),
        Index(value = ["occurredAt"]),
    ],
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amountMinor: Long,
    val currencyCode: String,
    val occurredAt: Long,
    val categoryId: Long,
    val merchantName: String?,
    val note: String?,
    val sourceType: ExpenseSource,
    val detectionId: Long?,
    val createdAt: Long,
    val updatedAt: Long,
)
