package com.rohan.expensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["categoryId"])]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val amount: Double,
    val categoryId: Long?,
    val date: Long, // Unix timestamp
    val notes: String? = null,
    val isRecurring: Boolean = false,
    val recurringType: String? = null, // DAILY, WEEKLY, MONTHLY, YEARLY
    val paymentMethod: String = PaymentMethod.CASH.name, // CASH, CARD, UPI, NET_BANKING
    val photoUri: String? = null, // Receipt photo URI
    val location: String? = null, // Optional location/merchant name
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class PaymentMethod(val displayName: String, val icon: String) {
    CASH("Cash", "💵"),
    CARD("Card", "💳"),
    UPI("UPI", "📱"),
    NET_BANKING("Net Banking", "🏦"),
    WALLET("Wallet", "👛"),
    OTHER("Other", "💰")
}
