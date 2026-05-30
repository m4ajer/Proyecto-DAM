package com.gestorAhorros.repository

import com.gestorAhorros.data.local.MovementDao
import com.gestorAhorros.data.model.Movement
import com.gestorAhorros.data.model.MovementRequest
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio de movimientos.
 * Funciona completamente offline usando Room.
 */
class MovementRepository(private val movementDao: MovementDao) {

    /** Flow con todos los movimientos locales (UI se actualiza automáticamente). */
    val movimientosLocales: Flow<List<Movement>> = movementDao.getAll()

    /**
     * Sincronizar (mantenido por compatibilidad).
     * Ahora solo limpia y no hace nada más.
     */
    suspend fun sincronizarDesdeServidor(userId: Int): Result<List<Movement>> {
        // Modo offline: ya tenemos los datos en Room
        return Result.success(emptyList())
    }

    /**
     * Crea un movimiento solo en la base de datos local.
     */
    suspend fun crear(request: MovementRequest, userId: Int): Long {
        val local = Movement(
            userId     = userId,
            categoryId = request.categoryId,
            descripcion = request.descripcion,
            importe    = request.importe,
            tipo       = request.tipo,
            fecha      = request.fecha,
            notas      = request.notas
        )
        return movementDao.insert(local)
    }

    /**
     * Actualiza un movimiento en la base de datos local.
     * Versión con parámetros simples para el ViewModel.
     */
    suspend fun actualizar(id: Int, request: MovementRequest, userId: Int) {
        val movement = Movement(
            id          = id,
            userId      = userId,
            categoryId  = request.categoryId,
            descripcion = request.descripcion,
            importe     = request.importe,
            tipo        = request.tipo,
            fecha       = request.fecha,
            notas       = request.notas
        )
        movementDao.update(movement)
    }

    /**
     * Actualiza un movimiento en la base de datos local.
     */
    suspend fun actualizar(movement: Movement) {
        movementDao.update(movement)
    }

    /**
     * Elimina un movimiento de la base de datos local.
     */
    suspend fun eliminar(movement: Movement) {
        movementDao.delete(movement)
    }

    /**
     * Elimina un movimiento (versión sin Result para el ViewModel).
     */
    suspend fun eliminarLocal(movement: Movement) {
        movementDao.delete(movement)
    }

    /** Totales del mes para el resumen del dashboard. */
    suspend fun getTotalIngresosEsteMes() = movementDao.getTotalIngresosEsteMes()
    suspend fun getTotalGastosEsteMes()   = movementDao.getTotalGastosEsteMes()

    /** Movimientos en un rango de fechas (yyyy-MM-dd). */
    fun getMovimientosPorRango(from: String, to: String) = movementDao.getByDateRange(from, to)

    /** Totales en un rango de fechas. */
    suspend fun getTotalIngresosPorRango(from: String, to: String) = movementDao.getTotalIngresosPorRango(from, to)
    suspend fun getTotalGastosPorRango(from: String, to: String)   = movementDao.getTotalGastosPorRango(from, to)
}