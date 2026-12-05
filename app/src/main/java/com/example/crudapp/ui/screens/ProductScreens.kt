package com.example.crudapp.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.crudapp.R
import com.example.crudapp.data.local.entity.ProductEntity
import com.example.crudapp.data.repository.ProductRepository
import com.example.crudapp.ui.viewmodel.ProductFormError
import com.example.crudapp.ui.viewmodel.ProductFormState
import com.example.crudapp.ui.viewmodel.ProductUiState
import com.example.crudapp.ui.viewmodel.ProductViewModel
import com.example.crudapp.ui.viewmodel.ProductViewModelFactory
import java.util.Locale

@Composable
fun ProductRoute(
    productRepository: ProductRepository,
    userName: String,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: ProductViewModel =
        viewModel(factory = ProductViewModelFactory(productRepository))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadProducts()
    }

    val form = uiState.form

    // El botón "atrás" del teléfono cierra el formulario en lugar de salir de la app
    BackHandler(enabled = form != null) {
        viewModel.onCancelForm()
    }

    if (form != null) {
        ProductFormScreen(
            form = form,
            error = uiState.formError,
            onNameChange = viewModel::onNameChange,
            onDescriptionChange = viewModel::onDescriptionChange,
            onPriceChange = viewModel::onPriceChange,
            onQuantityChange = viewModel::onQuantityChange,
            onSaveClick = viewModel::onSaveClick,
            onCancelClick = viewModel::onCancelForm,
            modifier = modifier
        )
    } else {
        ProductListScreen(
            uiState = uiState,
            userName = userName,
            onNewClick = viewModel::onNewProductClick,
            onEditClick = viewModel::onEditProductClick,
            onDeleteClick = viewModel::onDeleteRequest,
            onDeleteConfirm = viewModel::onDeleteConfirm,
            onDeleteDismiss = viewModel::onDeleteDismiss,
            onLogoutClick = onLogout,
            modifier = modifier
        )
    }
}

@Composable
fun ProductListScreen(
    uiState: ProductUiState,
    userName: String,
    onNewClick: () -> Unit,
    onEditClick: (ProductEntity) -> Unit,
    onDeleteClick: (ProductEntity) -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteDismiss: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(R.string.products_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.products_welcome, userName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            TextButton(onClick = onLogoutClick) {
                Text(text = stringResource(R.string.logout_button))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onNewClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(text = stringResource(R.string.product_new_button))
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (uiState.products.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.products_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.products, key = { it.id }) { product ->
                    ProductCard(
                        product = product,
                        onEditClick = { onEditClick(product) },
                        onDeleteClick = { onDeleteClick(product) }
                    )
                }
            }
        }
    }

    val productToDelete = uiState.productToDelete
    if (productToDelete != null) {
        AlertDialog(
            onDismissRequest = onDeleteDismiss,
            title = { Text(text = stringResource(R.string.delete_dialog_title)) },
            text = {
                Text(
                    text = stringResource(
                        R.string.delete_dialog_message,
                        productToDelete.name
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onDeleteConfirm,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(text = stringResource(R.string.delete_dialog_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = onDeleteDismiss) {
                    Text(text = stringResource(R.string.delete_dialog_cancel))
                }
            }
        )
    }
}

@Composable
private fun ProductCard(
    product: ProductEntity,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            if (product.description.isNotBlank()) {
                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = stringResource(R.string.product_price_label) + ": ₡" +
                        String.format(Locale.US, "%.2f", product.price),
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = stringResource(R.string.product_quantity_label) + ": " +
                        product.quantity,
                style = MaterialTheme.typography.bodyMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onEditClick) {
                    Text(text = stringResource(R.string.product_edit_button))
                }
                TextButton(
                    onClick = onDeleteClick,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(text = stringResource(R.string.product_delete_button))
                }
            }
        }
    }
}

@Composable
fun ProductFormScreen(
    form: ProductFormState,
    error: ProductFormError?,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onPriceChange: (String) -> Unit,
    onQuantityChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val errorMessage = when (error) {
        ProductFormError.NAME_REQUIRED -> stringResource(R.string.form_name_required)
        ProductFormError.PRICE_INVALID -> stringResource(R.string.form_price_invalid)
        ProductFormError.QUANTITY_INVALID -> stringResource(R.string.form_quantity_invalid)
        null -> null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = if (form.id == 0L) {
                stringResource(R.string.form_title_new)
            } else {
                stringResource(R.string.form_title_edit)
            },
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        OutlinedTextField(
            value = form.name,
            onValueChange = onNameChange,
            label = { Text(text = stringResource(R.string.form_name_label)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = form.description,
            onValueChange = onDescriptionChange,
            label = { Text(text = stringResource(R.string.form_description_label)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = form.price,
            onValueChange = onPriceChange,
            label = { Text(text = stringResource(R.string.form_price_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = form.quantity,
            onValueChange = onQuantityChange,
            label = { Text(text = stringResource(R.string.form_quantity_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = onSaveClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(text = stringResource(R.string.form_save_button))
        }

        OutlinedButton(
            onClick = onCancelClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(text = stringResource(R.string.form_cancel_button))
        }
    }
}
