package com.example.miniproyecto03.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PublicacionDao {

    @Insert
    suspend fun insertar(publicacion: PublicacionEntity)

    @Query("SELECT * FROM publicaciones ORDER BY id DESC")
    fun obtenerTodas(): Flow<List<PublicacionEntity>>

    @Query("DELETE FROM publicaciones WHERE id = :id")
    suspend fun eliminar(id: Int)
}