package com.gestorAhorros.data.local

import androidx.room.*
import com.gestorAhorros.data.model.Movement
import kotlinx.coroutines.flow.Flow

/**
 * DAO de Room para la entidad Movement.
 * Soporta modo offline con sincronización diferida.
 */
@Dao
interface MovementDao {

    /** Todos los movimientos del usuario local, ordenados por fecha descendente. */
    @Query("SELECT * FROM movements ORDER BY fecha DESC, id DESC")
    fun getAll(): Flow<List<Movement>>

    /** Movimientos filtrados por tipo. */
    @Query("SELECT * FROM movements WHERE tipo = :tipo ORDER BY fecha DESC")
    fun getByTipo(tipo: String): Flow<List<Movement>>

    /** Movimientos en rango de fechas. */
    @Query("SELECT * FROM movements WHERE fecha BETWEEN :from AND :to ORDER BY fecha DESC")
    fun getByDateRange(from: String, to: String): Flow<List<Movement>>

    /** Movimientos de una categoría específica. */
    @Query("SELECT * FROM movements WHERE categoryId = :categoryId ORDER BY fecha DESC")
    fun getByCategory(categoryId: Int): Flow<List<Movement>>

    /** Inserta un movimiento y devuelve su nuevo ID. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(movement: Movement): Long

    /** Inserta o reemplaza una lista de movimientos (sync desde servidor). */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(movements: List<Movement>)

    /** Actualiza un movimiento existente. */
    @Update
    suspend fun update(movement: Movement)

    /** Elimina un movimiento. */
    @Delete
    suspend fun delete(movement: Movement)

    /** Elimina todos los movimientos (logout o reset). */
    @Query("DELETE FROM movements")
    suspend fun deleteAll()

    /** Suma de ingresos del mes actual. */
    @Query("""
        SELECT COALESCE(SUM(importe), 0) FROM movements
        WHERE tipo = 'INGRESO'
          AND strftime('%Y-%m', fecha) = strftime('%Y-%m', 'now')
    """)
    suspend fun getTotalIngresosEsteMes(): Double

    /** Suma de gastos del mes actual. */
    @Query("""
        SELECT COALESCE(SUM(importe), 0) FROM movements
        WHERE tipo = 'GASTO'
          AND strftime('%Y-%m', fecha) = strftime('%Y-%m', 'now')
    """)
    suspend fun getTotalGastosEsteMes(): Double

    /** Suma de ingresos en un rango de fechas. */
    @Query("SELECT COALESCE(SUM(importe), 0) FROM movements WHERE tipo = 'INGRESO' AND fecha BETWEEN :from AND :to")
    suspend fun getTotalIngresosPorRango(from: String, to: String): Double

    /** Suma de gastos en un rango de fechas. */
    @Query("SELECT COALESCE(SUM(importe), 0) FROM movements WHERE tipo = 'GASTO' AND fecha BETWEEN :from AND :to")
    suspend fun getTotalGastosPorRango(from: String, to: String): Double
}
