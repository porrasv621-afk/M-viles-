package com.example.crudapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.crudapp.data.local.entity.ProductEntity
import com.example.crudapp.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProductViewModel(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductUiState())
    val uiState: StateFlow<ProductUiState> = _uiState.asStateFlow()

    // ---------- READ ----------
    fun loadProducts() {
        viewModelScope.launch {
            val products = productRepository.getAll()
            _uiState.update { it.copy(products = products) }
        }
    }

    // ---------- Formulario (CREATE / UPDATE) ----------
    fun onNewProductClick() {
        _uiState.update {
            it.copy(form = ProductFormState(), formError = null)
        }
    }

    fun onEditProductClick(product: ProductEntity) {
        _uiState.update {
            it.copy(
                form = ProductFormState(
                    id = product.id,
                    name = product.name,
                    description = product.description,
                    price = product.price.toString(),
                    quantity = product.quantity.toString()
                ),
                formError = null
            )
        }
    }

    fun onNameChange(value: String) = updateForm { it.copy(name = value) }

    fun onDescriptionChange(value: String) = updateForm { it.copy(description = value) }

    fun onPriceChange(value: String) = updateForm { it.copy(price = value) }

    fun onQuantityChange(value: String) = updateForm { it.copy(quantity = value) }

    private fun updateForm(transform: (ProductFormState) -> ProductFormState) {
        _uiState.update { state ->
            val form = state.form ?: return@update state
            state.copy(form = transform(form), formError = null)
        }
    }

    fun onCancelForm() {
        _uiState.update { it.copy(form = null, formError = null) }
    }

    fun onSaveClick() {
        val form = _uiState.value.form ?: return

        if (form.name.isBlank()) {
            setFormError(ProductFormError.NAME_REQUIRED)
            return
        }

        val price = form.price.trim().replace(',', '.').toDoubleOrNull()
        if (price == null || price < 0) {
            setFormError(ProductFormError.PRICE_INVALID)
            return
        }

        val quantity = form.quantity.trim().toIntOrNull()
        if (quantity == null || quantity < 0) {
            setFormError(ProductFormError.QUANTITY_INVALID)
            return
        }

        viewModelScope.launch {
            productRepository.save(
                ProductEntity(
                    id = form.id,
                    name = form.name.trim(),
                    description = form.description.trim(),
                    price = price,
                    quantity = quantity
                )
            )
            val products = productRepository.getAll()
            _uiState.update {
                it.copy(
                    products = products,
                    form = null,
                    formError = null
                )
            }
        }
    }

    private fun setFormError(error: ProductFormError) {
        _uiState.update { it.copy(formError = error) }
    }

    // ---------- DELETE ----------
    fun onDeleteRequest(product: ProductEntity) {
        _uiState.update { it.copy(productToDelete = product) }
    }

    fun onDeleteDismiss() {
        _uiState.update { it.copy(productToDelete = null) }
    }

    fun onDeleteConfirm() {
        val product = _uiState.value.productToDelete ?: return

        viewModelScope.launch {
            productRepository.delete(product.id)
            val products = productRepository.getAll()
            _uiState.update {
                it.copy(
                    products = products,
                    productToDelete = null
                )
            }
        }
    }
}
