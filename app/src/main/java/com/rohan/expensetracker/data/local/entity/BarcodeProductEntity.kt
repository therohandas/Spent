package com.rohan.expensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "barcode_products")
data class BarcodeProductEntity(
    @PrimaryKey
    val barcode: String,
    val productName: String,
    val price: Double,
    val createdAt: Long = System.currentTimeMillis()
)
