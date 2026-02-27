package com.rohan.expensetracker.domain.model

import androidx.compose.ui.graphics.Color

data class Category(
    val id: Long = 0,
    val name: String,
    val icon: String,
    val color: String,
    val isDefault: Boolean = false,
    val isVisible: Boolean = true,
    val displayOrder: Int = 0
) {
    fun getColorValue(): Color {
        return try {
            Color(android.graphics.Color.parseColor(color))
        } catch (e: Exception) {
            Color.Gray
        }
    }
}

// Default categories
object DefaultCategories {
    val categories = listOf(
        Category(
            name = "Food & Dining",
            icon = "🍔",
            color = "#FF5722",
            isDefault = true,
            displayOrder = 0
        ),
        Category(
            name = "Transport",
            icon = "🚗",
            color = "#2196F3",
            isDefault = true,
            displayOrder = 1
        ),
        Category(
            name = "Shopping",
            icon = "🛒",
            color = "#4CAF50",
            isDefault = true,
            displayOrder = 2
        ),
        Category(
            name = "Bills & Utilities",
            icon = "💡",
            color = "#607D8B",
            isDefault = true,
            displayOrder = 3
        ),
        Category(
            name = "Other",
            icon = "💰",
            color = "#9E9E9E",
            isDefault = true,
            displayOrder = 4
        )
    )
}
