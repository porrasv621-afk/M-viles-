package com.example.crudapp.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.crudapp.data.repository.ProductRepository
import com.example.crudapp.data.repository.UserRepository
import com.example.crudapp.ui.viewmodel.LoginViewModel
import com.example.crudapp.ui.viewmodel.LoginViewModelFactory

@Composable
fun AppRoot(
    userRepository: UserRepository,
    productRepository: ProductRepository,
    modifier: Modifier = Modifier
) {
    val loginViewModel: LoginViewModel =
        viewModel(factory = LoginViewModelFactory(userRepository))
    val loginState by loginViewModel.uiState.collectAsStateWithLifecycle()

    if (loginState.isAuthenticated) {
        ProductRoute(
            productRepository = productRepository,
            userName = loginState.userName,
            onLogout = { loginViewModel.logout() },
            modifier = modifier
        )
    } else {
        LoginScreen(
            modifier = modifier,
            uiState = loginState,
            onEmailChange = { loginViewModel.onEmailChange(it) },
            onPasswordChange = { loginViewModel.onPasswordChange(it) },
            onLoginClick = { loginViewModel.login() }
        )
    }
}
