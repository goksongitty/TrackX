package com.goksongitty.trackx.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.goksongitty.trackx.data.local.entity.CategoryEntity
import com.goksongitty.trackx.data.local.entity.ExpenseEntity
import com.goksongitty.trackx.domain.model.ExpenseSource
import com.goksongitty.trackx.domain.model.BudgetPeriodType
import com.goksongitty.trackx.data.local.entity.BudgetEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TrackXDatabaseTest {
    private lateinit var database: TrackXDatabase

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, TrackXDatabase::class.java)
            .addCallback(TrackXDatabase.budgetUniquenessCallback)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun expenseCrudStoresAndReturnsTheUpdatedExpense() = runTest {
        val categoryId = database.categoryDao().insert(
            CategoryEntity(
                name = "Food",
                iconKey = "restaurant",
                isArchived = false,
                createdAt = 1_735_689_600_000,
            )
        )

        val expenseId = database.expenseDao().insert(
            ExpenseEntity(
                amountMinor = 1250,
                currencyCode = "INR",
                occurredAt = 1_735_689_600_000,
                categoryId = categoryId,
                merchantName = "Canteen",
                note = "Lunch",
                sourceType = ExpenseSource.MANUAL,
                detectionId = null,
                createdAt = 1_735_689_600_000,
                updatedAt = 1_735_689_600_000,
            )
        )

        val inserted = database.expenseDao().getById(expenseId)
        assertNotNull(inserted)
        assertEquals(1250L, inserted?.amountMinor)

        database.expenseDao().update(
            inserted!!.copy(
                amountMinor = 1500,
                note = "Lunch with tea",
                updatedAt = 1_735_689_600_001,
            )
        )

        val updated = database.expenseDao().getById(expenseId)
        assertEquals(1500L, updated?.amountMinor)
        assertEquals("Lunch with tea", updated?.note)
        assertEquals(expenseId, database.expenseDao().observeAll().first().single().id)

        database.expenseDao().deleteById(expenseId)
        assertNull(database.expenseDao().getById(expenseId))
    }

    @Test
    fun categoryRejectsDuplicateNames() = runTest {
        database.categoryDao().insert(
            CategoryEntity(
                name = "Transport",
                iconKey = null,
                isArchived = false,
                createdAt = 1_735_689_600_000,
            )
        )

        var duplicateRejected = false
        try {
            database.categoryDao().insert(
                CategoryEntity(
                    name = "Transport",
                    iconKey = null,
                    isArchived = false,
                    createdAt = 1_735_689_600_001,
                )
            )
        } catch (_: Exception) {
            duplicateRejected = true
        }

        assertEquals(true, duplicateRejected)
    }

    @Test
    fun expenseRemainsAfterDatabaseCloseAndReopen() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "restart-verification.db"
        context.deleteDatabase(databaseName)

        val firstDatabase = Room.databaseBuilder(
            context,
            TrackXDatabase::class.java,
            databaseName,
        ).build()

        val categoryId = firstDatabase.categoryDao().insert(
            CategoryEntity(
                name = "Restart Test",
                iconKey = null,
                isArchived = false,
                createdAt = 1_735_689_600_000,
            )
        )
        val expenseId = firstDatabase.expenseDao().insert(
            ExpenseEntity(
                amountMinor = 2500,
                currencyCode = "INR",
                occurredAt = 1_735_689_600_000,
                categoryId = categoryId,
                merchantName = "Persistence Check",
                note = "Must survive reopen",
                sourceType = ExpenseSource.MANUAL,
                detectionId = null,
                createdAt = 1_735_689_600_000,
                updatedAt = 1_735_689_600_000,
            )
        )
        firstDatabase.close()

        val reopenedDatabase = Room.databaseBuilder(
            context,
            TrackXDatabase::class.java,
            databaseName,
        ).build()

        val persistedExpense = reopenedDatabase.expenseDao().getById(expenseId)
        assertNotNull(persistedExpense)
        assertEquals(2500L, persistedExpense?.amountMinor)
        assertEquals("Must survive reopen", persistedExpense?.note)

        reopenedDatabase.close()
        context.deleteDatabase(databaseName)
    }

    @Test
    fun budgetConstraintsAndExpenseAggregationWork() = runTest {
        val categoryId = database.categoryDao().insert(
            CategoryEntity(
                name = "Food",
                iconKey = "restaurant",
                isArchived = false,
                createdAt = 1_735_689_600_000,
            )
        )
        val periodStart = 1_735_689_600_000
        val periodEnd = 1_735_948_800_000

        database.budgetDao().insert(
            BudgetEntity(
                periodType = BudgetPeriodType.MONTHLY,
                periodStart = periodStart,
                limitMinor = 10_000,
                categoryId = null,
                createdAt = periodStart,
                updatedAt = periodStart,
            )
        )
        var duplicateOverallRejected = false
        try {
            database.budgetDao().insert(
                BudgetEntity(
                    periodType = BudgetPeriodType.MONTHLY,
                    periodStart = periodStart,
                    limitMinor = 12_000,
                    categoryId = null,
                    createdAt = periodStart,
                    updatedAt = periodStart,
                )
            )
        } catch (_: Exception) {
            duplicateOverallRejected = true
        }
        assertEquals(true, duplicateOverallRejected)

        database.expenseDao().insert(
            ExpenseEntity(
                amountMinor = 1250,
                currencyCode = "INR",
                occurredAt = periodStart,
                categoryId = categoryId,
                merchantName = null,
                note = null,
                sourceType = ExpenseSource.MANUAL,
                detectionId = null,
                createdAt = periodStart,
                updatedAt = periodStart,
            )
        )
        assertEquals(1250L, database.expenseDao().getOverallSpentMinor(periodStart, periodEnd))
        assertEquals(1250L, database.expenseDao().getCategorySpentMinor(categoryId, periodStart, periodEnd))
        assertEquals(1250L, database.expenseDao().getCategoryTotals(periodStart, periodEnd).single().totalMinor)
    }
}
