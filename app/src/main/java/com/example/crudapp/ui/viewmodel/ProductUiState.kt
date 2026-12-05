package com.example.crudapp.ui.viewmodel

import com.example.crudapp.data.local.entity.ProductEntity

data class ProductFormState(
    val id: Long = 0,
    val name: String = "",
    val description: String = "",
    val price: String = "",
    val quantity: String = ""
)

enum class ProductFormError {
    NAME_REQUIRED,
    PRICE_INVALID,
    QUANTITY_INVALID
}

data class ProductUiState(
    val products: List<ProductEntity> = emptyList(),
    // null = se muestra la lista; distinto de null = se muestra el formulario
    val form: ProductFormState? = null,
    val formError: ProductFormError? = null,
    val productToDelete: ProductEntity? = null
)
