package com.example.miniproyecto03.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.miniproyecto03.data.database.PublicacionEntity
import com.example.miniproyecto03.data.repository.PublicacionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PublicacionViewModel(
    private val repository: PublicacionRepository
) : ViewModel() {

    val publicaciones = repository.todasLasPublicaciones.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun insertar(publicacion: PublicacionEntity) {
        viewModelScope.launch {
            repository.insertar(publicacion)
        }
    }
}