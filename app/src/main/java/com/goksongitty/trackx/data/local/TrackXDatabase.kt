package com.goksongitty.trackx.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.goksongitty.trackx.data.local.converters.ExpenseSourceConverter
import com.goksongitty.trackx.data.local.dao.CategoryDao
import com.goksongitty.trackx.data.local.dao.ExpenseDao
import com.goksongitty.trackx.data.local.entity.CategoryEntity
import com.goksongitty.trackx.data.local.entity.ExpenseEntity

@Database(
    entities = [CategoryEntity::class, ExpenseEntity::class],
    version = 1,
    exportSchema = true,
)
@TypeConverters(ExpenseSourceConverter::class)
abstract class TrackXDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile
        private var instance: TrackXDatabase? = null

        fun getInstance(context: Context): TrackXDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TrackXDatabase::class.java,
                    "trackx.db",
                ).build().also { instance = it }
            }
    }
}
