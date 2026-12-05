package com.example.crudapp.data.local.database

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.crudapp.data.local.dao.ProductDao
import com.example.crudapp.data.local.dao.UserDao
import com.example.crudapp.data.local.entity.ProductEntity
import com.example.crudapp.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        ProductEntity::class
    ],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao
}
