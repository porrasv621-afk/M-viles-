package com.example.crudapp.di

import android.content.Context
import com.example.crudapp.data.local.database.DatabaseProvider
import com.example.crudapp.data.repository.ProductRepository
import com.example.crudapp.data.repository.UserRepository

class AppContainer(context: Context) {
    private val database = DatabaseProvider.getDatabase(context)

    val userRepository = UserRepository(database.userDao())

    val productRepository = ProductRepository(database.productDao())
}
