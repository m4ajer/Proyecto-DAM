package com.gestorAhorros.repository

import com.gestorAhorros.data.local.SessionManager
import com.gestorAhorros.data.local.UserDao
import com.gestorAhorros.data.model.User
import com.gestorAhorros.util.PasswordUtil

/**
 * Repositorio de autenticación local (offline).
 * Usa Room para almacenar usuarios y validar credenciales.
 */
class AuthRepository(
    private val userDao: UserDao,
    private val session: SessionManager
) {

    /**
     * Realiza el login local verificando credenciales contra Room.
     */
    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val user = userDao.getUserByEmail(email)
            if (user == null) {
                Result.failure(Exception("El email no está registrado"))
            } else {
                val passwordValida = PasswordUtil.verifyPassword(
                    password, user.salt, user.passwordHash
                )
                if (passwordValida) {
                    guardarSesion(user)
                    Result.success(user)
                } else {
                    Result.failure(Exception("Contraseña incorrecta"))
                }
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error al iniciar sesión: ${e.message}"))
        }
    }

    /**
     * Registra un nuevo usuario local.
     */
    suspend fun register(
        nombre: String,
        apellidos: String,
        email: String,
        password: String
    ): Result<User> {
        return try {
            // Verificar si el email ya existe
            val existente = userDao.getUserByEmail(email)
            if (existente != null) {
                return Result.failure(Exception("El email ya está registrado"))
            }

            // Generar salt y hash de contraseña
            val salt = PasswordUtil.generateSalt()
            val passwordHash = PasswordUtil.hashPassword(password, salt)
            val colorAvatar = PasswordUtil.generateRandomColor()

            // Crear usuario
            val nuevoUsuario = User(
                nombre = nombre,
                apellidos = apellidos,
                email = email,
                passwordHash = passwordHash,
                salt = salt,
                colorAvatar = colorAvatar
            )

            // Insertar en la base de datos
            val idGenerado = userDao.insert(nuevoUsuario)
            val usuarioCreado = nuevoUsuario.copy(id = idGenerado.toInt())

            // Guardar sesión
            guardarSesion(usuarioCreado)

            Result.success(usuarioCreado)
        } catch (e: Exception) {
            Result.failure(Exception("Error al registrar: ${e.message}"))
        }
    }

    /**
     * Cierra la sesión local.
     */
    fun logout() {
        session.cerrarSesion()
    }

    /**
     * Obtiene los datos del usuario actual.
     */
    fun getUsuarioActual(): User? {
        val userId = session.userId
        return null // Se obtendrá del DAO de forma asíncrona
    }

    private fun guardarSesion(user: User) {
        session.userId = user.id
        session.nombre = "${user.nombre} ${user.apellidos}"
        session.email = user.email
        session.colorAvatar = user.colorAvatar
    }
}