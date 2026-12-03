package com.example.miniproyecto03.data.repository

import com.example.miniproyecto03.data.database.PublicacionDao
import com.example.miniproyecto03.data.database.PublicacionEntity
import kotlinx.coroutines.flow.Flow

class PublicacionRepository(
    private val publicacionDao: PublicacionDao
) {

    val todasLasPublicaciones: Flow<List<PublicacionEntity>> =
        publicacionDao.obtenerTodas()

    suspend fun insertar(publicacion: PublicacionEntity) {
        publicacionDao.insertar(publicacion)
    }

    suspend fun eliminar(id: Int) {
        publicacionDao.eliminar(id)
    }
}