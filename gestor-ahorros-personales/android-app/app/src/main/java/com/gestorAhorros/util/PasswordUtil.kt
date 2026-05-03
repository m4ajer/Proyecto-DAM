package com.gestorAhorros.util

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

/**
 * Utilidad para gestionar el hash de contraseñas de forma segura.
 * Usa SHA-256 con salt aleatorio.
 */
object PasswordUtil {

    /**
     * Genera un salt aleatorio de 16 bytes.
     */
    fun generateSalt(): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        return Base64.getEncoder().encodeToString(salt)
    }

    /**
     * Genera el hash de la contraseña usando SHA-256 con salt.
     */
    fun hashPassword(password: String, salt: String): String {
        val saltBytes = Base64.getDecoder().decode(salt)
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(saltBytes)
        val hashedBytes = digest.digest(password.toByteArray(Charsets.UTF_8))
        return Base64.getEncoder().encodeToString(hashedBytes)
    }

    /**
     * Verifica si una contraseña coincide con el hash almacenado.
     */
    fun verifyPassword(password: String, salt: String, storedHash: String): Boolean {
        val computedHash = hashPassword(password, salt)
        return computedHash == storedHash
    }

    /**
     * Genera un color aleatorio en formato hexadecimal para el avatar.
     */
    fun generateRandomColor(): String {
        val colors = listOf(
            "#F44336", "#E91E63", "#9C27B0", "#673AB7",
            "#3F51B5", "#2196F3", "#03A9F4", "#00BCD4",
            "#009688", "#4CAF50", "#8BC34A", "#CDDC39",
            "#FFEB3B", "#FFC107", "#FF9800", "#FF5722"
        )
        return colors.random()
    }
}