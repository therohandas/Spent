package com.rohan.expensetracker.domain.model

import com.rohan.expensetracker.data.local.entity.PaymentMethod

data class Expense(
    val id: Long = 0,
    val title: String,
    val amount: Double,
    val category: Category?,
    val date: Long,
    val notes: String? = null,
    val isRecurring: Boolean = false,
    val recurringType: RecurringType? = null,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val photoUri: String? = null,
    val location: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class RecurringType {
    DAILY, WEEKLY, MONTHLY, YEARLY
}
