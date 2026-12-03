package com.example.miniproyecto03

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.example.miniproyecto03.data.database.AppDatabase
import com.example.miniproyecto03.data.repository.PublicacionRepository
import com.example.miniproyecto03.ui.screens.InicioScreen
import com.example.miniproyecto03.viewmodel.PublicacionViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "publicaciones_db"
        ).build()

        val repository = PublicacionRepository(database.publicacionDao())

        setContent {
            val publicacionViewModel: PublicacionViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return PublicacionViewModel(repository) as T
                    }
                }
            )

            InicioScreen(publicacionViewModel)
        }
    }
}