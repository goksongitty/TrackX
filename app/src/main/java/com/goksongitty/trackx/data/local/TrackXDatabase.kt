package com.goksongitty.trackx.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.RoomDatabase.Callback
import com.goksongitty.trackx.data.local.converters.ExpenseSourceConverter
import com.goksongitty.trackx.data.local.converters.BudgetPeriodTypeConverter
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.goksongitty.trackx.data.local.dao.BudgetDao
import com.goksongitty.trackx.data.local.dao.CategoryDao
import com.goksongitty.trackx.data.local.dao.ExpenseDao
import com.goksongitty.trackx.data.local.entity.BudgetEntity
import com.goksongitty.trackx.data.local.entity.CategoryEntity
import com.goksongitty.trackx.data.local.entity.ExpenseEntity

@Database(
    entities = [CategoryEntity::class, ExpenseEntity::class, BudgetEntity::class],
    version = 2,
    exportSchema = true,
)
@TypeConverters(ExpenseSourceConverter::class, BudgetPeriodTypeConverter::class)
abstract class TrackXDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun budgetDao(): BudgetDao

    companion object {
        @Volatile
        private var instance: TrackXDatabase? = null

        val budgetUniquenessCallback = object : Callback() {
            override fun onOpen(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TRIGGER IF NOT EXISTS `budget_overall_unique_insert`
                    BEFORE INSERT ON `budgets`
                    WHEN NEW.categoryId IS NULL AND EXISTS (
                        SELECT 1 FROM `budgets`
                        WHERE periodStart = NEW.periodStart AND categoryId IS NULL
                    )
                    BEGIN
                        SELECT RAISE(ABORT, 'duplicate overall monthly budget');
                    END
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TRIGGER IF NOT EXISTS `budget_category_unique_insert`
                    BEFORE INSERT ON `budgets`
                    WHEN NEW.categoryId IS NOT NULL AND EXISTS (
                        SELECT 1 FROM `budgets`
                        WHERE periodStart = NEW.periodStart AND categoryId = NEW.categoryId
                    )
                    BEGIN
                        SELECT RAISE(ABORT, 'duplicate category monthly budget');
                    END
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TRIGGER IF NOT EXISTS `budget_overall_unique_update`
                    BEFORE UPDATE ON `budgets`
                    WHEN NEW.categoryId IS NULL AND EXISTS (
                        SELECT 1 FROM `budgets`
                        WHERE periodStart = NEW.periodStart
                          AND categoryId IS NULL
                          AND id != NEW.id
                    )
                    BEGIN
                        SELECT RAISE(ABORT, 'duplicate overall monthly budget');
                    END
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TRIGGER IF NOT EXISTS `budget_category_unique_update`
                    BEFORE UPDATE ON `budgets`
                    WHEN NEW.categoryId IS NOT NULL AND EXISTS (
                        SELECT 1 FROM `budgets`
                        WHERE periodStart = NEW.periodStart
                          AND categoryId = NEW.categoryId
                          AND id != NEW.id
                    )
                    BEGIN
                        SELECT RAISE(ABORT, 'duplicate category monthly budget');
                    END
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): TrackXDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TrackXDatabase::class.java,
                    "trackx.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(budgetUniquenessCallback)
                    .build()
                    .also { instance = it }
            }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `budgets` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `periodType` TEXT NOT NULL,
                        `periodStart` INTEGER NOT NULL,
                        `limitMinor` INTEGER NOT NULL,
                        `categoryId` INTEGER,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        FOREIGN KEY(`categoryId`) REFERENCES `categories`(`id`)
                        ON UPDATE CASCADE ON DELETE RESTRICT
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_budgets_periodStart_categoryId` ON `budgets` (`periodStart`, `categoryId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_budgets_periodStart` ON `budgets` (`periodStart`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_budgets_categoryId` ON `budgets` (`categoryId`)")
                db.execSQL(
                    """
                    CREATE TRIGGER IF NOT EXISTS `budget_overall_unique_insert`
                    BEFORE INSERT ON `budgets`
                    WHEN NEW.categoryId IS NULL AND EXISTS (
                        SELECT 1 FROM `budgets`
                        WHERE periodStart = NEW.periodStart AND categoryId IS NULL
                    )
                    BEGIN SELECT RAISE(ABORT, 'duplicate overall monthly budget'); END
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TRIGGER IF NOT EXISTS `budget_category_unique_insert`
                    BEFORE INSERT ON `budgets`
                    WHEN NEW.categoryId IS NOT NULL AND EXISTS (
                        SELECT 1 FROM `budgets`
                        WHERE periodStart = NEW.periodStart AND categoryId = NEW.categoryId
                    )
                    BEGIN SELECT RAISE(ABORT, 'duplicate category monthly budget'); END
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TRIGGER IF NOT EXISTS `budget_overall_unique_update`
                    BEFORE UPDATE ON `budgets`
                    WHEN NEW.categoryId IS NULL AND EXISTS (
                        SELECT 1 FROM `budgets`
                        WHERE periodStart = NEW.periodStart
                          AND categoryId IS NULL
                          AND id != NEW.id
                    )
                    BEGIN SELECT RAISE(ABORT, 'duplicate overall monthly budget'); END
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TRIGGER IF NOT EXISTS `budget_category_unique_update`
                    BEFORE UPDATE ON `budgets`
                    WHEN NEW.categoryId IS NOT NULL AND EXISTS (
                        SELECT 1 FROM `budgets`
                        WHERE periodStart = NEW.periodStart
                          AND categoryId = NEW.categoryId
                          AND id != NEW.id
                    )
                    BEGIN SELECT RAISE(ABORT, 'duplicate category monthly budget'); END
                    """.trimIndent()
                )
            }
        }
    }
}
