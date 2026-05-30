package com.gestorAhorros.ui.dashboard

import androidx.lifecycle.*
import com.gestorAhorros.data.model.Movement
import com.gestorAhorros.repository.CategoryRepository
import com.gestorAhorros.repository.MovementRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed class FiltroFecha {
    object Ultimos30Dias : FiltroFecha()
    data class FechaPersonalizada(val fecha: String) : FiltroFecha() // "yyyy-MM-dd"

    fun toRango(): Pair<String, String> = when (this) {
        is Ultimos30Dias -> LocalDate.now().minusDays(30).toString() to LocalDate.now().toString()
        is FechaPersonalizada -> fecha to fecha
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    private val movRepo: MovementRepository,
    private val catRepo: CategoryRepository,
    private val userId: Int
) : ViewModel() {

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _filtro = MutableStateFlow<FiltroFecha>(FiltroFecha.Ultimos30Dias)
    val filtroActual: LiveData<FiltroFecha> = _filtro.asLiveData()

    val movimientos: LiveData<List<Movement>> = _filtro
        .flatMapLatest { filtro ->
            val (from, to) = filtro.toRango()
            movRepo.getMovimientosPorRango(from, to)
        }
        .asLiveData()

    private val _totalIngresos = MutableLiveData(0.0)
    val totalIngresos: LiveData<Double> = _totalIngresos

    private val _totalGastos = MutableLiveData(0.0)
    val totalGastos: LiveData<Double> = _totalGastos

    private val _balance = MutableLiveData(0.0)
    val balance: LiveData<Double> = _balance

    init {
        cargarMovimientos()
    }

    fun cargarMovimientos() {
        _cargando.value = true
        viewModelScope.launch {
            catRepo.verificarCategorias()
            actualizarTotales()
            _cargando.value = false
        }
    }

    fun sincronizar() {
        cargarMovimientos()
    }

    fun aplicarFiltro(filtro: FiltroFecha) {
        _filtro.value = filtro
        viewModelScope.launch { actualizarTotales() }
    }

    fun eliminar(movement: Movement) {
        viewModelScope.launch {
            movRepo.eliminarLocal(movement)
            actualizarTotales()
        }
    }

    private suspend fun actualizarTotales() {
        val (from, to) = _filtro.value.toRango()
        val ingresos = movRepo.getTotalIngresosPorRango(from, to)
        val gastos   = movRepo.getTotalGastosPorRango(from, to)
        _totalIngresos.value = ingresos
        _totalGastos.value   = gastos
        _balance.value       = ingresos - gastos
    }
}
