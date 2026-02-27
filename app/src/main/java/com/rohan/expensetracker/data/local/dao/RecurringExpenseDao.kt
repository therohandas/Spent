package com.rohan.expensetracker.data.local.dao

import androidx.room.*
import com.rohan.expensetracker.data.local.entity.RecurringExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurringExpenseDao {

    @Query("SELECT * FROM recurring_expenses WHERE isActive = 1")
    fun getActiveRecurringExpenses(): Flow<List<RecurringExpenseEntity>>

    @Query("SELECT * FROM recurring_expenses WHERE id = :id")
    suspend fun getRecurringExpenseById(id: Long): RecurringExpenseEntity?

    @Query("SELECT * FROM recurring_expenses WHERE baseExpenseId = :expenseId")
    suspend fun getRecurringExpenseByBaseId(expenseId: Long): RecurringExpenseEntity?

    @Query("SELECT * FROM recurring_expenses WHERE nextDueDate <= :date AND isActive = 1")
    suspend fun getDueRecurringExpenses(date: Long): List<RecurringExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecurringExpense(recurringExpense: RecurringExpenseEntity): Long

    @Update
    suspend fun updateRecurringExpense(recurringExpense: RecurringExpenseEntity)

    @Delete
    suspend fun deleteRecurringExpense(recurringExpense: RecurringExpenseEntity)

    @Query("UPDATE recurring_expenses SET isActive = :isActive WHERE id = :id")
    suspend fun setRecurringExpenseActive(id: Long, isActive: Boolean)

    @Query("UPDATE recurring_expenses SET nextDueDate = :nextDueDate WHERE id = :id")
    suspend fun updateNextDueDate(id: Long, nextDueDate: Long)

    @Query("DELETE FROM recurring_expenses")
    suspend fun deleteAllRecurring()
}
