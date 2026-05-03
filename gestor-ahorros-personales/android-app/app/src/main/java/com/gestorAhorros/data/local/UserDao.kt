package com.gestorAhorros.data.local

import androidx.room.*
import com.gestorAhorros.data.model.User
import kotlinx.coroutines.flow.Flow

/**
 * DAO de Room para la entidad User.
 * Gestiona las operaciones de autenticación y gestión de usuarios.
 */
@Dao
interface UserDao {

    /**
     * Busca un usuario por su email.
     */
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    /**
     * Busca un usuario por su ID.
     */
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Int): User?

    /**
     * Verifica las credenciales del usuario.
     * @return El usuario si las credenciales son válidas, null si no.
     */
    @Query("SELECT * FROM users WHERE email = :email AND passwordHash = :passwordHash LIMIT 1")
    suspend fun verifyCredentials(email: String, passwordHash: String): User?

    /**
     * Inserta un nuevo usuario.
     * @return El ID del usuario insertado.
     */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: User): Long

    /**
     * Actualiza los datos del usuario (nombre, apellidos).
     */
    @Update
    suspend fun update(user: User)

    /**
     * Actualiza la contraseña del usuario.
     */
    @Query("UPDATE users SET passwordHash = :newPasswordHash, salt = :newSalt WHERE id = :userId")
    suspend fun updatePassword(userId: Int, newPasswordHash: String, newSalt: String)

    /**
     * Elimina un usuario y todos sus movimientos.
     */
    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun delete(userId: Int)

    /**
     * Obtiene el total de movimientos de un usuario.
     */
    @Query("SELECT COUNT(*) FROM movements WHERE userId = :userId")
    suspend fun getTotalMovimientos(userId: Int): Int
}