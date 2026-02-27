package com.rohan.expensetracker.di

import android.content.Context
import androidx.room.Room
import com.rohan.expensetracker.data.local.AppDatabase
import com.rohan.expensetracker.data.local.dao.BudgetDao
import com.rohan.expensetracker.data.local.dao.CategoryDao
import com.rohan.expensetracker.data.local.dao.ExpenseDao
import com.rohan.expensetracker.data.local.dao.RecurringExpenseDao
import com.rohan.expensetracker.data.local.dao.BarcodeProductDao
import com.rohan.expensetracker.data.local.dao.GoalDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3, AppDatabase.MIGRATION_3_4)
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideExpenseDao(database: AppDatabase): ExpenseDao {
        return database.expenseDao()
    }

    @Provides
    @Singleton
    fun provideCategoryDao(database: AppDatabase): CategoryDao {
        return database.categoryDao()
    }

    @Provides
    @Singleton
    fun provideBudgetDao(database: AppDatabase): BudgetDao {
        return database.budgetDao()
    }

    @Provides
    @Singleton
    fun provideRecurringExpenseDao(database: AppDatabase): RecurringExpenseDao {
        return database.recurringExpenseDao()
    }

    @Provides
    @Singleton
    fun provideBarcodeProductDao(database: AppDatabase): BarcodeProductDao {
        return database.barcodeProductDao()
    }

    @Provides
    @Singleton
    fun provideGoalDao(database: AppDatabase): GoalDao {
        return database.goalDao()
    }
}
