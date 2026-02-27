package com.rohan.expensetracker.data.repository

import android.content.Context
import com.rohan.expensetracker.data.local.dao.CategoryDao
import com.rohan.expensetracker.data.local.dao.ExpenseDao
import com.rohan.expensetracker.data.local.mapper.toDomain
import com.rohan.expensetracker.data.local.mapper.toEntity
import com.rohan.expensetracker.domain.model.Expense
import com.rohan.expensetracker.widget.WidgetUpdateUtil
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepository @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val categoryDao: CategoryDao,
    @ApplicationContext private val context: Context
) {
    fun getAllExpenses(): Flow<List<Expense>> {
        return expenseDao.getAllExpenses().map { entities ->
            entities.map { entity ->
                val category = entity.categoryId?.let { categoryDao.getCategoryById(it)?.toDomain() }
                entity.toDomain(category)
            }
        }
    }

    suspend fun getAllExpensesList(): List<Expense> {
        return expenseDao.getAllExpensesList().map { entity ->
            val category = entity.categoryId?.let { categoryDao.getCategoryById(it)?.toDomain() }
            entity.toDomain(category)
        }
    }

    suspend fun getExpenseById(id: Long): Expense? {
        val entity = expenseDao.getExpenseById(id) ?: return null
        val category = entity.categoryId?.let { categoryDao.getCategoryById(it)?.toDomain() }
        return entity.toDomain(category)
    }

    fun getExpensesByDateRange(startDate: Long, endDate: Long): Flow<List<Expense>> {
        return expenseDao.getExpensesByDateRange(startDate, endDate).map { entities ->
            entities.map { entity ->
                val category = entity.categoryId?.let { categoryDao.getCategoryById(it)?.toDomain() }
                entity.toDomain(category)
            }
        }
    }

    fun getExpensesByCategory(categoryId: Long): Flow<List<Expense>> {
        return expenseDao.getExpensesByCategory(categoryId).map { entities ->
            entities.map { entity ->
                val category = entity.categoryId?.let { categoryDao.getCategoryById(it)?.toDomain() }
                entity.toDomain(category)
            }
        }
    }

    fun searchExpenses(query: String): Flow<List<Expense>> {
        return expenseDao.searchExpenses(query).map { entities ->
            entities.map { entity ->
                val category = entity.categoryId?.let { categoryDao.getCategoryById(it)?.toDomain() }
                entity.toDomain(category)
            }
        }
    }

    fun filterExpenses(
        categoryId: Long?,
        startDate: Long?,
        endDate: Long?,
        minAmount: Double?,
        maxAmount: Double?
    ): Flow<List<Expense>> {
        return expenseDao.filterExpenses(categoryId, startDate, endDate, minAmount, maxAmount)
            .map { entities ->
                entities.map { entity ->
                    val category = entity.categoryId?.let { categoryDao.getCategoryById(it)?.toDomain() }
                    entity.toDomain(category)
                }
            }
    }

    fun getTotalSpentInRange(startDate: Long, endDate: Long): Flow<Double?> {
        return expenseDao.getTotalSpentInRange(startDate, endDate)
    }

    fun getTotalSpentByCategoryInRange(categoryId: Long, startDate: Long, endDate: Long): Flow<Double?> {
        return expenseDao.getTotalSpentByCategoryInRange(categoryId, startDate, endDate)
    }

    suspend fun insertExpense(expense: Expense): Long {
        val id = expenseDao.insertExpense(expense.toEntity())
        WidgetUpdateUtil.refreshAllWidgets(context)
        return id
    }

    suspend fun updateExpense(expense: Expense) {
        expenseDao.updateExpense(expense.toEntity())
        WidgetUpdateUtil.refreshAllWidgets(context)
    }

    suspend fun deleteExpense(expense: Expense) {
        expenseDao.deleteExpense(expense.toEntity())
        WidgetUpdateUtil.refreshAllWidgets(context)
    }

    suspend fun deleteExpenseById(id: Long) {
        expenseDao.deleteExpenseById(id)
        WidgetUpdateUtil.refreshAllWidgets(context)
    }
}
