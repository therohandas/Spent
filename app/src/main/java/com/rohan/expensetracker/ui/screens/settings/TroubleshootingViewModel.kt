package com.rohan.expensetracker.ui.screens.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.ViewModel
import com.rohan.expensetracker.data.local.dao.BarcodeProductDao
import com.rohan.expensetracker.data.local.dao.BudgetDao
import com.rohan.expensetracker.data.local.dao.CategoryDao
import com.rohan.expensetracker.data.local.dao.ExpenseDao
import com.rohan.expensetracker.data.local.dao.GoalDao
import com.rohan.expensetracker.data.local.dao.RecurringExpenseDao
import com.rohan.expensetracker.data.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TroubleshootingViewModel @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val categoryDao: CategoryDao,
    private val budgetDao: BudgetDao,
    private val goalDao: GoalDao,
    private val recurringExpenseDao: RecurringExpenseDao,
    private val barcodeProductDao: BarcodeProductDao,
    private val categoryRepository: CategoryRepository,
    private val dataStore: DataStore<Preferences>
) : ViewModel() {

    suspend fun getExpenseCount(): Int {
        return expenseDao.getAllExpensesList().size
    }

    suspend fun resetPreferences() {
        dataStore.edit { it.clear() }
    }

    suspend fun deleteAllData() {
        expenseDao.deleteAllExpenses()
        categoryDao.deleteAllCategories()
        budgetDao.deleteAllBudgets()
        goalDao.deleteAllGoals()
        recurringExpenseDao.deleteAllRecurring()
        barcodeProductDao.deleteAllProducts()
        dataStore.edit { it.clear() }
        // Re-seed default categories so the app stays usable
        categoryRepository.initializeDefaultCategories()
    }
}

