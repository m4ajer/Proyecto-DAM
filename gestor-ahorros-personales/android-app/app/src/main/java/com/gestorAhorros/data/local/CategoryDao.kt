package com.gestorAhorros.data.local

import androidx.room.*
import com.gestorAhorros.data.model.Category
import kotlinx.coroutines.flow.Flow

/**
 * DAO de Room para la entidad Category.
 * Permite caché local de las categorías del servidor.
 */
@Dao
interface CategoryDao {

    /** Devuelve todas las categorías como Flow (observable). */
    @Query("SELECT * FROM categories ORDER BY tipo, nombre")
    fun getAll(): Flow<List<Category>>

    /** Devuelve categorías filtradas por tipo. */
    @Query("SELECT * FROM categories WHERE tipo = :tipo ORDER BY nombre")
    fun getByTipo(tipo: String): Flow<List<Category>>

    /** Inserta o reemplaza una lista de categorías (refresh desde servidor). */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<Category>)

    /** Elimina todas las categorías (para refrescar desde la API). */
    @Query("DELETE FROM categories")
    suspend fun deleteAll()

    /** Devuelve una categoría por su ID. */
    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getById(id: Int): Category?
}
