package com.rohan.expensetracker.ui.screens.settings

import androidx.lifecycle.ViewModel
import com.rohan.expensetracker.data.local.dao.ExpenseDao
import com.rohan.expensetracker.data.local.entity.ExpenseEntity
import com.rohan.expensetracker.sync.CloudSyncManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SyncSettingsViewModel @Inject constructor(
    val cloudSyncManager: CloudSyncManager,
    private val expenseDao: ExpenseDao
) : ViewModel() {

    suspend fun getAllExpenseEntities(): List<ExpenseEntity> {
        return expenseDao.getAllExpensesList()
    }

    suspend fun insertExpenseEntities(entities: List<ExpenseEntity>) {
        entities.forEach { expenseDao.insertExpense(it) }
    }
}
