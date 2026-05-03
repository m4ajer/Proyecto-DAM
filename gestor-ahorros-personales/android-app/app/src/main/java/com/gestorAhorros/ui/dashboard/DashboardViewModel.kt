package com.gestorAhorros.ui.dashboard

import androidx.lifecycle.*
import com.gestorAhorros.data.model.Movement
import com.gestorAhorros.repository.CategoryRepository
import com.gestorAhorros.repository.MovementRepository
import kotlinx.coroutines.launch

/**
 * ViewModel del dashboard principal.
 * Funciona completamente offline usando Room.
 */
class DashboardViewModel(
    private val movRepo: MovementRepository,
    private val catRepo: CategoryRepository,
    private val userId: Int
) : ViewModel() {

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    /** Lista de movimientos observada desde Room (actualización reactiva). */
    val movimientos: LiveData<List<Movement>> = movRepo.movimientosLocales.asLiveData()

    private val _totalIngresos = MutableLiveData(0.0)
    val totalIngresos: LiveData<Double> = _totalIngresos

    private val _totalGastos = MutableLiveData(0.0)
    val totalGastos: LiveData<Double> = _totalGastos

    private val _balance = MutableLiveData(0.0)
    val balance: LiveData<Double> = _balance

    init {
        cargarMovimientos()
    }

    /** Carga los movimientos y actualiza los totales. */
    fun cargarMovimientos() {
        _cargando.value = true
        viewModelScope.launch {
            // Asegurar que las categorías existan
            catRepo.verificarCategorias()

            // Actualizar totales desde Room
            actualizarTotales()
            _cargando.value = false
        }
    }

    /** Sincronizar (mantenido por compatibilidad, ahora solo actualiza totales). */
    fun sincronizar() {
        cargarMovimientos()
    }

    fun eliminar(movement: Movement) {
        viewModelScope.launch {
            movRepo.eliminarLocal(movement)
            actualizarTotales()
        }
    }

    private suspend fun actualizarTotales() {
        val ingresos = movRepo.getTotalIngresosEsteMes()
        val gastos   = movRepo.getTotalGastosEsteMes()
        _totalIngresos.value = ingresos
        _totalGastos.value   = gastos
        _balance.value       = ingresos - gastos
    }
}