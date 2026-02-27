package com.rohan.expensetracker.ui.screens.expense

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rohan.expensetracker.data.local.dao.RecurringExpenseDao
import com.rohan.expensetracker.data.local.entity.PaymentMethod
import com.rohan.expensetracker.data.local.entity.RecurringExpenseEntity
import com.rohan.expensetracker.data.preferences.UserPreferences
import com.rohan.expensetracker.data.repository.CategoryRepository
import com.rohan.expensetracker.data.repository.ExpenseRepository
import com.rohan.expensetracker.domain.model.Category
import com.rohan.expensetracker.domain.model.Expense
import com.rohan.expensetracker.domain.model.RecurringType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class AddEditExpenseUiState(
    val title: String = "",
    val amount: String = "",
    val selectedCategory: Category? = null,
    val suggestedCategory: Category? = null,
    val date: Long = System.currentTimeMillis(),
    val notes: String = "",
    val location: String = "",
    val isRecurring: Boolean = false,
    val recurringType: RecurringType = RecurringType.MONTHLY,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val photoUri: String? = null,
    val categories: List<Category> = emptyList(),
    val currency: String = "₹",
    val isLoading: Boolean = false,
    val isEditMode: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AddEditExpenseViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository,
    private val recurringExpenseDao: RecurringExpenseDao,
    private val userPreferences: UserPreferences,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val expenseId: Long? = savedStateHandle.get<Long>("expenseId")
    
    private val _uiState = MutableStateFlow(AddEditExpenseUiState())
    val uiState: StateFlow<AddEditExpenseUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            combine(
                categoryRepository.getVisibleCategories(),
                userPreferences.currency
            ) { categories, currency ->
                Pair(categories, currency)
            }.collect { (categories, currency) ->
                _uiState.update { it.copy(categories = categories, currency = currency) }
            }
        }


        // Load expense if editing
        expenseId?.let { id ->
            viewModelScope.launch {
                val expense = expenseRepository.getExpenseById(id)
                expense?.let { exp ->
                    _uiState.update {
                        it.copy(
                            title = exp.title,
                            amount = exp.amount.toString(),
                            selectedCategory = exp.category,
                            date = exp.date,
                            notes = exp.notes ?: "",
                            location = exp.location ?: "",
                            isRecurring = exp.isRecurring,
                            recurringType = exp.recurringType ?: RecurringType.MONTHLY,
                            paymentMethod = exp.paymentMethod,
                            photoUri = exp.photoUri,
                            isEditMode = true
                        )
                    }
                }
            }
        }
    }

    fun updateTitle(title: String) {
        _uiState.update { it.copy(title = title, error = null) }
        // Auto-categorization: suggest category based on past expenses with similar title
        if (title.length >= 3 && _uiState.value.selectedCategory == null) {
            viewModelScope.launch {
                val allExpenses = expenseRepository.getAllExpensesList()
                val matchingExpense = allExpenses.firstOrNull { expense ->
                    expense.title.contains(title, ignoreCase = true) && expense.category != null
                }
                matchingExpense?.category?.let { suggested ->
                    _uiState.update { it.copy(suggestedCategory = suggested) }
                } ?: _uiState.update { it.copy(suggestedCategory = null) }
            }
        } else if (title.length < 3) {
            _uiState.update { it.copy(suggestedCategory = null) }
        }
    }

    fun updateAmount(amount: String) {
        // Only allow valid decimal numbers
        if (amount.isEmpty() || amount.matches(Regex("^\\d*\\.?\\d*$"))) {
            _uiState.update { it.copy(amount = amount, error = null) }
        }
    }

    fun updateCategory(category: Category?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateDate(date: Long) {
        _uiState.update { it.copy(date = date) }
    }

    fun updateNotes(notes: String) {
        _uiState.update { it.copy(notes = notes) }
    }
    
    fun updateLocation(location: String) {
        _uiState.update { it.copy(location = location) }
    }

    fun updateIsRecurring(isRecurring: Boolean) {
        _uiState.update { it.copy(isRecurring = isRecurring) }
    }

    fun updateRecurringType(type: RecurringType) {
        _uiState.update { it.copy(recurringType = type) }
    }
    
    fun updatePaymentMethod(method: PaymentMethod) {
        _uiState.update { it.copy(paymentMethod = method) }
    }
    
    fun updatePhotoUri(uri: String?) {
        _uiState.update { it.copy(photoUri = uri) }
    }

    fun saveExpense() {
        val state = _uiState.value
        
        // Validation
        if (state.title.isBlank()) {
            _uiState.update { it.copy(error = "Please enter a title") }
            return
        }
        
        val amount = state.amount.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            _uiState.update { it.copy(error = "Please enter a valid amount") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                val expense = Expense(
                    id = expenseId ?: 0,
                    title = state.title.trim(),
                    amount = amount,
                    category = state.selectedCategory,
                    date = state.date,
                    notes = state.notes.ifBlank { null },
                    location = state.location.ifBlank { null },
                    isRecurring = state.isRecurring,
                    recurringType = if (state.isRecurring) state.recurringType else null,
                    paymentMethod = state.paymentMethod,
                    photoUri = state.photoUri
                )

                val savedId = if (state.isEditMode) {
                    expenseRepository.updateExpense(expense)
                    expense.id
                } else {
                    expenseRepository.insertExpense(expense)
                }

                // Handle recurring expense
                if (state.isRecurring) {
                    val nextDueDate = calculateNextDueDate(state.date, state.recurringType)
                    val existingRecurring = recurringExpenseDao.getRecurringExpenseByBaseId(savedId)
                    
                    if (existingRecurring != null) {
                        recurringExpenseDao.updateRecurringExpense(
                            existingRecurring.copy(
                                frequency = state.recurringType.name,
                                nextDueDate = nextDueDate
                            )
                        )
                    } else {
                        recurringExpenseDao.insertRecurringExpense(
                            RecurringExpenseEntity(
                                baseExpenseId = savedId,
                                frequency = state.recurringType.name,
                                nextDueDate = nextDueDate,
                                isActive = true
                            )
                        )
                    }
                }

                _uiState.update { it.copy(isLoading = false, isSaved = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun deleteExpense() {
        expenseId?.let { id ->
            viewModelScope.launch {
                expenseRepository.deleteExpenseById(id)
                _uiState.update { it.copy(isSaved = true) }
            }
        }
    }

    private fun calculateNextDueDate(currentDate: Long, type: RecurringType): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = currentDate
        
        when (type) {
            RecurringType.DAILY -> calendar.add(Calendar.DAY_OF_MONTH, 1)
            RecurringType.WEEKLY -> calendar.add(Calendar.WEEK_OF_YEAR, 1)
            RecurringType.MONTHLY -> calendar.add(Calendar.MONTH, 1)
            RecurringType.YEARLY -> calendar.add(Calendar.YEAR, 1)
        }
        
        return calendar.timeInMillis
    }
}
