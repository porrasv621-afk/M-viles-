package com.example.crudapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.crudapp.data.repository.ProductRepository
import kotlin.reflect.KClass

class ProductViewModelFactory(
    private val productRepository: ProductRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: KClass<T>,
        extras: CreationExtras
    ): T {
        if (modelClass == ProductViewModel::class) {
            @Suppress("UNCHECKED_CAST")
            return ProductViewModel(productRepository) as T
        }

        throw IllegalArgumentException("Clase ViewModel desconocida")
    }
}
