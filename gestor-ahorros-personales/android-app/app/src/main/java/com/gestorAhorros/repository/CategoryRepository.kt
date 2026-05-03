package com.gestorAhorros.repository

import com.gestorAhorros.data.local.CategoryDao
import com.gestorAhorros.data.model.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/**
 * Repositorio de categorías.
 * Funciona completamente offline con categorías predefinidas.
 */
class CategoryRepository(private val categoryDao: CategoryDao) {

    /** Flow observable con todas las categorías locales. */
    val todasLasCategorias: Flow<List<Category>> = categoryDao.getAll()

    /** Flow filtrado por tipo (INGRESO o GASTO). */
    fun categoriasPorTipo(tipo: String): Flow<List<Category>> = categoryDao.getByTipo(tipo)

    /**
     * Verifica si existen categorías en la base de datos.
     * Si no existen, inserta las categorías predefinidas.
     */
    suspend fun verificarCategorias() {
        val existentes = categoryDao.getAll().first()
        if (existentes.isEmpty()) {
            categoryDao.insertAll(categoriasPredefinidas)
        }
    }

    /**
     * Sincronizar (mantenido por compatibilidad).
     * Ahora solo verifica que existan categorías.
     */
    suspend fun sincronizarCategorias() {
        verificarCategorias()
    }

    companion object {
        /** Categorías predefinidas para la aplicación. */
        val categoriasPredefinidas = listOf(
            // Ingresos
            Category(1, "Salario", "INGRESO", "💰", "#4CAF50"),
            Category(2, "Freelance", "INGRESO", "💻", "#8BC34A"),
            Category(3, "Inversión", "INGRESO", "📈", "#009688"),
            Category(4, "Regalo", "INGRESO", "🎁", "#00BCD4"),
            Category(5, "Venta", "INGRESO", "🏷️", "#03A9F4"),
            Category(6, "Otros Ingresos", "INGRESO", "📥", "#2196F3"),

            // Gastos
            Category(7, "Alimentación", "GASTO", "🍎", "#F44336"),
            Category(8, "Transporte", "GASTO", "🚗", "#E91E63"),
            Category(9, "Vivienda", "GASTO", "🏠", "#9C27B0"),
            Category(10, "Salud", "GASTO", "🏥", "#673AB7"),
            Category(11, "Educación", "GASTO", "📚", "#3F51B5"),
            Category(12, "Ocio", "GASTO", "🎬", "#536DFE"),
            Category(13, "Ropa", "GASTO", "👕", "#FF5722"),
            Category(14, "Tecnología", "GASTO", "📱", "#795548"),
            Category(15, "Restaurantes", "GASTO", "🍽️", "#FF9800"),
            Category(16, "Suscripciones", "GASTO", "📱", "#FF7043"),
            Category(17, "Otros Gastos", "GASTO", "📤", "#607D8B")
        )
    }
}
