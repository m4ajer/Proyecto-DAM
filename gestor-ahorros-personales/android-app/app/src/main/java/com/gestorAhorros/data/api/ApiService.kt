package com.gestorAhorros.data.api

import com.gestorAhorros.data.model.*
import retrofit2.Response
import retrofit2.http.*

/**
 * Interfaz Retrofit que define todos los endpoints del backend REST.
 *
 * La URL base se configura en RetrofitClient.
 * El token se envía automáticamente mediante el interceptor AuthInterceptor.
 *
 * NOTA: Los endpoints de autenticación ya no se usan (app funciona offline).
 * Se mantienen por compatibilidad con el backend si se desea usar en el futuro.
 */
interface ApiService {

    // ============================================================
    // Autenticación (no usada en modo offline)
    // ============================================================

    /** POST /api/auth/register - Ya no se usa */
    @POST("api/auth/register")
    suspend fun register(@Body body: Map<String, String>): Response<Map<String, Any>>

    /** POST /api/auth/login - Ya no se usa */
    @POST("api/auth/login")
    suspend fun login(@Body body: Map<String, String>): Response<Map<String, Any>>

    /** POST /api/auth/logout - Ya no se usa */
    @POST("api/auth/logout")
    suspend fun logout(): Response<MensajeResponse>

    // ============================================================
    // Categorías
    // ============================================================

    /** GET /api/categories */
    @GET("api/categories")
    suspend fun getCategories(): Response<List<Category>>

    /** GET /api/categories?tipo=GASTO */
    @GET("api/categories")
    suspend fun getCategoriesByTipo(@Query("tipo") tipo: String): Response<List<Category>>

    // ============================================================
    // Movimientos
    // ============================================================

    /**
     * GET /api/movements
     * Filtros opcionales: userId, categoryId, from (yyyy-MM-dd), to (yyyy-MM-dd)
     */
    @GET("api/movements")
    suspend fun getMovements(
        @Query("userId")     userId: Int,
        @Query("categoryId") categoryId: Int? = null,
        @Query("from")       from: String? = null,
        @Query("to")         to: String? = null
    ): Response<List<Movement>>

    /** POST /api/movements */
    @POST("api/movements")
    suspend fun createMovement(@Body body: MovementRequest): Response<Movement>

    /** PUT /api/movements/{id} */
    @PUT("api/movements/{id}")
    suspend fun updateMovement(
        @Path("id") id: Int,
        @Body body: MovementRequest
    ): Response<Movement>

    /** DELETE /api/movements/{id} */
    @DELETE("api/movements/{id}")
    suspend fun deleteMovement(@Path("id") id: Int): Response<MensajeResponse>
}

/** DTO genérico para respuestas de mensaje del servidor */
data class MensajeResponse(val mensaje: String)
