package com.rohan.expensetracker.data.repository

import com.rohan.expensetracker.data.local.dao.BudgetDao
import com.rohan.expensetracker.data.local.dao.CategoryDao
import com.rohan.expensetracker.data.local.dao.ExpenseDao
import com.rohan.expensetracker.data.local.mapper.toDomain
import com.rohan.expensetracker.data.local.mapper.toEntity
import com.rohan.expensetracker.domain.model.Budget
import com.rohan.expensetracker.domain.model.BudgetPeriod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepository @Inject constructor(
    private val budgetDao: BudgetDao,
    private val categoryDao: CategoryDao,
    private val expenseDao: ExpenseDao
) {
    fun getAllBudgets(): Flow<List<Budget>> {
        return budgetDao.getAllBudgets().map { entities ->
            entities.map { entity ->
                val category = entity.categoryId?.let { categoryDao.getCategoryById(it)?.toDomain() }
                val (startDate, endDate) = getDateRangeForPeriod(BudgetPeriod.valueOf(entity.period))
                val spent = if (entity.categoryId != null) {
                    expenseDao.getTotalSpentByCategoryInRange(entity.categoryId, startDate, endDate).first() ?: 0.0
                } else {
                    expenseDao.getTotalSpentInRange(startDate, endDate).first() ?: 0.0
                }
                entity.toDomain(category, spent)
            }
        }
    }

    suspend fun getBudgetById(id: Long): Budget? {
        val entity = budgetDao.getBudgetById(id) ?: return null
        val category = entity.categoryId?.let { categoryDao.getCategoryById(it)?.toDomain() }
        val (startDate, endDate) = getDateRangeForPeriod(BudgetPeriod.valueOf(entity.period))
        val spent = if (entity.categoryId != null) {
            expenseDao.getTotalSpentByCategoryInRange(entity.categoryId, startDate, endDate).first() ?: 0.0
        } else {
            expenseDao.getTotalSpentInRange(startDate, endDate).first() ?: 0.0
        }
        return entity.toDomain(category, spent)
    }

    fun getBudgetsByPeriod(period: BudgetPeriod): Flow<List<Budget>> {
        return budgetDao.getBudgetsByPeriod(period.name).map { entities ->
            entities.map { entity ->
                val category = entity.categoryId?.let { categoryDao.getCategoryById(it)?.toDomain() }
                val (startDate, endDate) = getDateRangeForPeriod(period)
                val spent = if (entity.categoryId != null) {
                    expenseDao.getTotalSpentByCategoryInRange(entity.categoryId, startDate, endDate).first() ?: 0.0
                } else {
                    expenseDao.getTotalSpentInRange(startDate, endDate).first() ?: 0.0
                }
                entity.toDomain(category, spent)
            }
        }
    }

    suspend fun insertBudget(budget: Budget): Long {
        return budgetDao.insertBudget(budget.toEntity())
    }

    suspend fun updateBudget(budget: Budget) {
        budgetDao.updateBudget(budget.toEntity())
    }

    suspend fun deleteBudget(budget: Budget) {
        budgetDao.deleteBudget(budget.toEntity())
    }

    private fun getDateRangeForPeriod(period: BudgetPeriod): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        val endDate = calendar.timeInMillis

        when (period) {
            BudgetPeriod.DAILY -> {
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
            }
            BudgetPeriod.WEEKLY -> {
                calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
            }
            BudgetPeriod.MONTHLY -> {
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
            }
        }
        val startDate = calendar.timeInMillis

        return Pair(startDate, endDate)
    }
}
