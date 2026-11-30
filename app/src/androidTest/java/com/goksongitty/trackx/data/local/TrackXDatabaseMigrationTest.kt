package com.goksongitty.trackx.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TrackXDatabaseMigrationTest {
    @get:Rule
    val migrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        TrackXDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory(),
    )

    @Test
    fun migrationFrom1To2PreservesExistingData() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseName = "migration-1-to-2.db"
        context.deleteDatabase(databaseName)

        migrationTestHelper.createDatabase(databaseName, 1).use { database ->
            database.execSQL(
                """
                INSERT INTO categories (id, name, iconKey, isArchived, createdAt)
                VALUES (1, 'Migration Food', NULL, 0, 1735689600000)
                """.trimIndent()
            )
            database.execSQL(
                """
                INSERT INTO expenses
                (id, amountMinor, currencyCode, occurredAt, categoryId, merchantName, note,
                 sourceType, detectionId, createdAt, updatedAt)
                VALUES (1, 2500, 'INR', 1735689600000, 1, 'Migration Shop', 'Preserved',
                        'MANUAL', NULL, 1735689600000, 1735689600000)
                """.trimIndent()
            )
        }

        migrationTestHelper.runMigrationsAndValidate(
            databaseName,
            2,
            true,
            TrackXDatabase.MIGRATION_1_2,
        ).use { database ->
            database.query(
                "SELECT COUNT(*) FROM categories WHERE id = 1 AND name = 'Migration Food'"
            ).use { cursor ->
                cursor.moveToFirst()
                assertEquals(1, cursor.getInt(0))
            }
            database.query(
                "SELECT amountMinor, note FROM expenses WHERE id = 1"
            ).use { cursor ->
                cursor.moveToFirst()
                assertEquals(2500L, cursor.getLong(0))
                assertEquals("Preserved", cursor.getString(1))
            }

            database.execSQL(
                """
                INSERT INTO budgets
                (periodType, periodStart, limitMinor, categoryId, createdAt, updatedAt)
                VALUES ('MONTHLY', 1735689600000, 10000, NULL, 1735689600000, 1735689600000)
                """.trimIndent()
            )

            var duplicateRejected = false
            try {
                database.execSQL(
                    """
                    INSERT INTO budgets
                    (periodType, periodStart, limitMinor, categoryId, createdAt, updatedAt)
                    VALUES ('MONTHLY', 1735689600000, 12000, NULL, 1735689600000, 1735689600000)
                    """.trimIndent()
                )
            } catch (_: Exception) {
                duplicateRejected = true
            }
            assertEquals(true, duplicateRejected)
        }
    }
}
