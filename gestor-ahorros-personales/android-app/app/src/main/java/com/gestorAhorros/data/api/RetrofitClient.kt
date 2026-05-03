package com.gestorAhorros.data.api

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Singleton que configura y provee el cliente Retrofit.
 *
 * Incluye:
 *  - Logging de peticiones/respuestas en modo debug.
 *  - Interceptor de autenticación que añade el token Bearer.
 *  - Timeouts generosos para redes lentas.
 */
object RetrofitClient {

    private var baseUrl: String = "http://10.0.2.2:8080/gestor-ahorros/"
    private var token: String? = null

    /** Instancia única del ApiService (lazy init después de llamar a init()) */
    lateinit var apiService: ApiService
        private set

    /**
     * Inicializa Retrofit con la URL base indicada.
     * Debe llamarse una sola vez desde GestorAhorrosApp.onCreate().
     */
    fun init(url: String) {
        baseUrl = url
        apiService = crearRetrofit().create(ApiService::class.java)
    }

    /** Actualiza el token de autenticación (llamar tras login exitoso). */
    fun setToken(newToken: String?) {
        token = newToken
        // Re-crear el cliente con el nuevo token
        apiService = crearRetrofit().create(ApiService::class.java)
    }

    private fun crearRetrofit(): Retrofit {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val authInterceptor = Interceptor { chain ->
            val request = chain.request().newBuilder().apply {
                token?.let { addHeader("Authorization", "Bearer $it") }
                addHeader("Accept", "application/json")
                addHeader("Content-Type", "application/json")
            }.build()
            chain.proceed(request)
        }

        val httpClient = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
