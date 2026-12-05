package com.example.crudapp.data.repository

import com.example.crudapp.data.local.dao.ProductDao
import com.example.crudapp.data.local.entity.ProductEntity

class ProductRepository(private val productDao: ProductDao) {

    suspend fun getAll(): List<ProductEntity> {
        return productDao.getAll()
    }

    suspend fun getById(id: Long): ProductEntity? {
        return productDao.getById(id)
    }

    // Si el producto es nuevo (id = 0) lo crea; si ya existe lo actualiza
    suspend fun save(product: ProductEntity) {
        if (product.id == 0L) {
            productDao.insert(product)
        } else {
            productDao.update(product)
        }
    }

    suspend fun delete(id: Long) {
        productDao.deleteById(id)
    }
}
