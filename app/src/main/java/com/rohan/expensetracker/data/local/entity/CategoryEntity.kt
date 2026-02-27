package com.rohan.expensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val icon: String, // Emoji or icon name
    val color: String, // Hex color code
    val isDefault: Boolean = false,
    val isVisible: Boolean = true, // Controls if category appears in expense form
    val displayOrder: Int = 0 // Custom order for categories
)
