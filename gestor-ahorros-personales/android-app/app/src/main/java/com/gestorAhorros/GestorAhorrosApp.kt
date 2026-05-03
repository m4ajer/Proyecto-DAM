package com.gestorAhorros

import android.app.Application
import com.gestorAhorros.data.local.AppDatabase
import com.gestorAhorros.data.api.RetrofitClient

/**
 * Clase Application principal.
 * Inicializa componentes globales: Retrofit y Room.
 */
class GestorAhorrosApp : Application() {

    /** Instancia de la base de datos Room (accesible globalmente para simplificar) */
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }

    override fun onCreate() {
        super.onCreate()
        // Inicializar el cliente Retrofit con la URL base desde BuildConfig
        RetrofitClient.init(BuildConfig.BASE_URL)
    }
}
