package com.gestorAhorros.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Gestiona la sesión del usuario usando EncryptedSharedPreferences.
 * Almacena de forma segura el userId, nombre, email y color del avatar.
 */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences

    init {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        prefs = EncryptedSharedPreferences.create(
            context,
            "gestor_ahorros_session",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    var userId: Int
        get() = prefs.getInt(KEY_USER_ID, -1)
        set(value) = prefs.edit().putInt(KEY_USER_ID, value).apply()

    var nombre: String?
        get() = prefs.getString(KEY_NOMBRE, null)
        set(value) = prefs.edit().putString(KEY_NOMBRE, value).apply()

    var email: String?
        get() = prefs.getString(KEY_EMAIL, null)
        set(value) = prefs.edit().putString(KEY_EMAIL, value).apply()

    var colorAvatar: String?
        get() = prefs.getString(KEY_COLOR_AVATAR, null)
        set(value) = prefs.edit().putString(KEY_COLOR_AVATAR, value).apply()

    val isLoggedIn: Boolean
        get() = userId != -1

    /** Limpia todos los datos de sesión (logout). */
    fun cerrarSesion() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_USER_ID     = "userId"
        private const val KEY_NOMBRE      = "nombre"
        private const val KEY_EMAIL       = "email"
        private const val KEY_COLOR_AVATAR = "colorAvatar"
    }
}
