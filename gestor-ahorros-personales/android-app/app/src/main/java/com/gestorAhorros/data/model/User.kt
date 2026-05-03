package com.gestorAhorros.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entidad de usuario para la base de datos local Room.
 * Almacena las credenciales del usuario de forma segura.
 */
@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val apellidos: String,
    val email: String,
    val passwordHash: String,
    val salt: String,
    val colorAvatar: String, // Color hexadecimal para el avatar
    val fechaRegistro: Long = System.currentTimeMillis()
)

/**
 * DTO para almacenar la sesión del usuario en memoria/SharedPreferences.
 */
data class UserSession(
    val userId: Int,
    val nombre: String,
    val email: String,
    val colorAvatar: String
)