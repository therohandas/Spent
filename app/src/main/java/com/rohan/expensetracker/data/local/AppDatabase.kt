package com.rohan.expensetracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.rohan.expensetracker.data.local.dao.BarcodeProductDao
import com.rohan.expensetracker.data.local.dao.BudgetDao
import com.rohan.expensetracker.data.local.dao.CategoryDao
import com.rohan.expensetracker.data.local.dao.ExpenseDao
import com.rohan.expensetracker.data.local.dao.GoalDao
import com.rohan.expensetracker.data.local.dao.RecurringExpenseDao
import com.rohan.expensetracker.data.local.entity.BarcodeProductEntity
import com.rohan.expensetracker.data.local.entity.BudgetEntity
import com.rohan.expensetracker.data.local.entity.CategoryEntity
import com.rohan.expensetracker.data.local.entity.ExpenseEntity
import com.rohan.expensetracker.data.local.entity.GoalEntity
import com.rohan.expensetracker.data.local.entity.RecurringExpenseEntity

@Database(
    entities = [
        ExpenseEntity::class,
        CategoryEntity::class,
        BudgetEntity::class,
        RecurringExpenseEntity::class,
        BarcodeProductEntity::class,
        GoalEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun categoryDao(): CategoryDao
    abstract fun budgetDao(): BudgetDao
    abstract fun recurringExpenseDao(): RecurringExpenseDao
    abstract fun barcodeProductDao(): BarcodeProductDao
    abstract fun goalDao(): GoalDao

    companion object {
        const val DATABASE_NAME = "expense_tracker_db"
        
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                INSTANCE = instance
                instance
            }
        }
        
        fun closeDatabase() {
            INSTANCE?.close()
            INSTANCE = null
        }
        
        // Migration from v1 to v2 - Add category visibility fields
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE categories ADD COLUMN isVisible INTEGER NOT NULL DEFAULT 1")
                database.execSQL("ALTER TABLE categories ADD COLUMN displayOrder INTEGER NOT NULL DEFAULT 0")
            }
        }
        
        // Migration from v2 to v3 - Add barcode_products table
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS barcode_products (
                        barcode TEXT NOT NULL PRIMARY KEY,
                        productName TEXT NOT NULL,
                        price REAL NOT NULL,
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
            }
        }
        
        // Migration from v3 to v4 - Add goals table
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS goals (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        targetAmount REAL NOT NULL,
                        savedAmount REAL NOT NULL DEFAULT 0.0,
                        icon TEXT NOT NULL DEFAULT '🎯',
                        color INTEGER NOT NULL DEFAULT ${0xFF6750A4},
                        targetDate INTEGER,
                        isCompleted INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
            }
        }
    }
}
