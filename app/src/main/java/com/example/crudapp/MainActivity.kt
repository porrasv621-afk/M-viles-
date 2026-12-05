package com.example.crudapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.crudapp.ui.screens.AppRoot
import com.example.crudapp.ui.theme.CrudAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as CrudApplication).appContainer
        setContent {
            CrudAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppRoot(
                        userRepository = appContainer.userRepository,
                        productRepository = appContainer.productRepository,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
