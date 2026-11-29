package com.example.notas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.example.notas.ui.navigation.AppNavHost

/**
 * MAINACTIVITY: PUNTO DE ENTRADA DE LA APP
 *
 * Solo muestra el NavHost. No crea ni el repositorio ni los ViewModels:
 * - el repositorio lo crea AppContainer,
 * - cada pantalla pide su ViewModel con viewModel(factory = AppContainer.xxxFactory).
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AppNavHost()
            }
        }
    }
}
