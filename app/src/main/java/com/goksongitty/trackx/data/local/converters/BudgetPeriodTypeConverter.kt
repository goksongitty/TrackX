package com.goksongitty.trackx.data.local.converters

import androidx.room.TypeConverter
import com.goksongitty.trackx.domain.model.BudgetPeriodType

class BudgetPeriodTypeConverter {
    @TypeConverter
    fun toDatabaseValue(value: BudgetPeriodType?): String? = value?.name

    @TypeConverter
    fun fromDatabaseValue(value: String?): BudgetPeriodType? =
        value?.let { runCatching { BudgetPeriodType.valueOf(it) }.getOrNull() }
}
