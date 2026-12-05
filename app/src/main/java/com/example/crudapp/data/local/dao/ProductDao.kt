package com.example.crudapp.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import com.example.crudapp.data.local.entity.ProductEntity

@Dao
interface ProductDao {

    // CREATE
    @Insert
    suspend fun insert(product: ProductEntity)

    // READ
    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE ASC")
    suspend fun getAll(): List<ProductEntity>

    @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
    suspend fun getById(productId: Long): ProductEntity?

    // UPDATE
    @Update
    suspend fun update(product: ProductEntity)

    // DELETE
    @Query("DELETE FROM products WHERE id = :productId")
    suspend fun deleteById(productId: Long)
}
