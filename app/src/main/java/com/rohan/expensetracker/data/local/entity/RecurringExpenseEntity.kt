package com.rohan.expensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "recurring_expenses",
    foreignKeys = [
        ForeignKey(
            entity = ExpenseEntity::class,
            parentColumns = ["id"],
            childColumns = ["baseExpenseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["baseExpenseId"])]
)
data class RecurringExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val baseExpenseId: Long,
    val frequency: String, // DAILY, WEEKLY, MONTHLY, YEARLY
    val nextDueDate: Long,
    val isActive: Boolean = true
)
