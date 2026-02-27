package com.rohan.expensetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rohan.expensetracker.data.local.entity.BarcodeProductEntity

@Dao
interface BarcodeProductDao {
    @Query("SELECT * FROM barcode_products WHERE barcode = :barcode LIMIT 1")
    suspend fun getByBarcode(barcode: String): BarcodeProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: BarcodeProductEntity)

    @Query("SELECT * FROM barcode_products ORDER BY createdAt DESC")
    suspend fun getAll(): List<BarcodeProductEntity>

    @Query("DELETE FROM barcode_products WHERE barcode = :barcode")
    suspend fun delete(barcode: String)

    @Query("DELETE FROM barcode_products")
    suspend fun deleteAllProducts()
}
