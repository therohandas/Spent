package com.rohan.expensetracker.domain.model

data class Budget(
    val id: Long = 0,
    val categoryId: Long?, // null means overall budget
    val category: Category? = null,
    val limit: Double,
    val period: BudgetPeriod,
    val startDate: Long = System.currentTimeMillis(),
    val spent: Double = 0.0
) {
    val remaining: Double
        get() = limit - spent
    
    val percentUsed: Float
        get() = if (limit > 0) (spent / limit * 100).toFloat().coerceIn(0f, 100f) else 0f
    
    val isExceeded: Boolean
        get() = spent > limit
}

enum class BudgetPeriod {
    DAILY, WEEKLY, MONTHLY
}
