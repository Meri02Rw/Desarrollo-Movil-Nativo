package com.example.practica14

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "marcadores")
data class MarcadorEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val latitude: Double,

    val longitude: Double,

    val title: String
)