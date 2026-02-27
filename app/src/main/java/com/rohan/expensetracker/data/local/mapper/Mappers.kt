package com.rohan.expensetracker.data.local.mapper

import com.rohan.expensetracker.data.local.entity.BudgetEntity
import com.rohan.expensetracker.data.local.entity.CategoryEntity
import com.rohan.expensetracker.data.local.entity.ExpenseEntity
import com.rohan.expensetracker.data.local.entity.PaymentMethod
import com.rohan.expensetracker.domain.model.Budget
import com.rohan.expensetracker.domain.model.BudgetPeriod
import com.rohan.expensetracker.domain.model.Category
import com.rohan.expensetracker.domain.model.Expense
import com.rohan.expensetracker.domain.model.RecurringType

// Expense Mappers
fun ExpenseEntity.toDomain(category: Category?): Expense {
    return Expense(
        id = id,
        title = title,
        amount = amount,
        category = category,
        date = date,
        notes = notes,
        isRecurring = isRecurring,
        recurringType = recurringType?.let { RecurringType.valueOf(it) },
        paymentMethod = try { PaymentMethod.valueOf(paymentMethod) } catch (_: Exception) { PaymentMethod.CASH },
        photoUri = photoUri,
        location = location,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun Expense.toEntity(): ExpenseEntity {
    return ExpenseEntity(
        id = id,
        title = title,
        amount = amount,
        categoryId = category?.id,
        date = date,
        notes = notes,
        isRecurring = isRecurring,
        recurringType = recurringType?.name,
        paymentMethod = paymentMethod.name,
        photoUri = photoUri,
        location = location,
        createdAt = createdAt,
        updatedAt = System.currentTimeMillis()
    )
}

// Category Mappers
fun CategoryEntity.toDomain(): Category {
    return Category(
        id = id,
        name = name,
        icon = icon,
        color = color,
        isDefault = isDefault,
        isVisible = isVisible,
        displayOrder = displayOrder
    )
}

fun Category.toEntity(): CategoryEntity {
    return CategoryEntity(
        id = id,
        name = name,
        icon = icon,
        color = color,
        isDefault = isDefault,
        isVisible = isVisible,
        displayOrder = displayOrder
    )
}

// Budget Mappers
fun BudgetEntity.toDomain(category: Category? = null, spent: Double = 0.0): Budget {
    return Budget(
        id = id,
        categoryId = categoryId,
        category = category,
        limit = limit,
        period = BudgetPeriod.valueOf(period),
        startDate = startDate,
        spent = spent
    )
}

fun Budget.toEntity(): BudgetEntity {
    return BudgetEntity(
        id = id,
        categoryId = categoryId,
        limit = limit,
        period = period.name,
        startDate = startDate
    )
}
