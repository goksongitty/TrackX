package com.goksongitty.trackx.data.local.converters

import androidx.room.TypeConverter
import com.goksongitty.trackx.domain.model.ExpenseSource

class ExpenseSourceConverter {
    @TypeConverter
    fun toStoredValue(source: ExpenseSource): String = source.name

    @TypeConverter
    fun toExpenseSource(value: String): ExpenseSource = ExpenseSource.valueOf(value)
}
