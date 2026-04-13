package com.example.firstapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.firstapp.data.local.AppDatabase
import com.example.firstapp.data.repository.TareaRepository
import com.example.firstapp.ui.screens.MainAppContainer // IMPORTANTE: Importar el nuevo contenedor
import com.example.firstapp.viewModel.MainViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Inicialización de base de datos y repositorio
        val database = AppDatabase.getDatabase(this)
        val repository = TareaRepository(database.tareaDao())

        // 2. Creación del ViewModel con Factory (Corrigiendo el Unchecked cast)
        val viewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(repository) as T
            }
        })[MainViewModel::class.java]

        enableEdgeToEdge()

        setContent {
            // Usa el tema de tu aplicación (por defecto es el nombre de tu proyecto + Theme)
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // CAMBIO AQUÍ: Llamamos a MainAppContainer que es el que tiene las Tabs
                    MainAppContainer(viewModel = viewModel)
                }
            }
        }
    }
}