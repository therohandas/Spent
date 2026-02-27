package com.rohan.expensetracker.ui.screens.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rohan.expensetracker.data.local.dao.BarcodeProductDao
import com.rohan.expensetracker.data.local.dao.CategoryDao
import com.rohan.expensetracker.data.local.dao.ExpenseDao
import com.rohan.expensetracker.data.local.entity.BarcodeProductEntity
import com.rohan.expensetracker.data.local.entity.CategoryEntity
import com.rohan.expensetracker.data.local.entity.ExpenseEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class BarcodeScannerViewModel @Inject constructor(
    private val barcodeProductDao: BarcodeProductDao,
    private val expenseDao: ExpenseDao,
    private val categoryDao: CategoryDao
) : ViewModel() {

    val categories: StateFlow<List<CategoryEntity>> = categoryDao.getVisibleCategories()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun lookupBarcode(barcode: String, onResult: (BarcodeProductEntity?) -> Unit) {
        viewModelScope.launch {
            val product = withContext(Dispatchers.IO) {
                barcodeProductDao.getByBarcode(barcode)
            }
            onResult(product)
        }
    }

    fun saveAndAddExpense(barcode: String, name: String, price: Double, quantity: Int, categoryId: Long?) {
        viewModelScope.launch(Dispatchers.IO) {
            // Save barcode → product mapping for future scans
            barcodeProductDao.insert(
                BarcodeProductEntity(
                    barcode = barcode,
                    productName = name,
                    price = price
                )
            )

            // Add as expense
            val totalAmount = price * quantity
            expenseDao.insertExpense(
                ExpenseEntity(
                    title = name,
                    amount = totalAmount,
                    categoryId = categoryId,
                    date = System.currentTimeMillis(),
                    notes = "Scanned barcode: $barcode" + if (quantity > 1) " (×$quantity)" else ""
                )
            )
        }
    }
}
