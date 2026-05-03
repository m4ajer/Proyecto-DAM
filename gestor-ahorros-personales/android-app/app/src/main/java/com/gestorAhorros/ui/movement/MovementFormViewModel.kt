package com.gestorAhorros.ui.movement

import androidx.lifecycle.*
import com.gestorAhorros.data.model.Category
import com.gestorAhorros.data.model.Movement
import com.gestorAhorros.data.model.MovementRequest
import com.gestorAhorros.repository.CategoryRepository
import com.gestorAhorros.repository.MovementRepository
import kotlinx.coroutines.launch

/**
 * ViewModel del formulario de movimiento.
 */
class MovementFormViewModel(
    private val movRepo: MovementRepository,
    private val catRepo: CategoryRepository,
    private val userId: Int
) : ViewModel() {

    val categorias: LiveData<List<Category>> = catRepo.todasLasCategorias.asLiveData()

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    private val _resultado = MutableLiveData<Result<Movement>>()
    val resultado: LiveData<Result<Movement>> = _resultado

    /**
     * Crea o actualiza un movimiento según si id > 0.
     */
    fun guardar(
        id: Int,
        categoryId: Int,
        descripcion: String,
        importe: Double,
        tipo: String,
        fecha: String,
        notas: String
    ) {
        _cargando.value = true
        val request = MovementRequest(categoryId, descripcion, importe, tipo, fecha, notas)

        viewModelScope.launch {
            try {
                if (id > 0) {
                    movRepo.actualizar(id, request, userId)
                    _resultado.value = Result.success(Movement(id, userId, categoryId, descripcion, importe, tipo, fecha, notas))
                } else {
                    val idGenerado = movRepo.crear(request, userId)
                    _resultado.value = Result.success(Movement(idGenerado.toInt(), userId, categoryId, descripcion, importe, tipo, fecha, notas))
                }
            } catch (e: Exception) {
                _resultado.value = Result.failure(e)
            }
            _cargando.value = false
        }
    }
}
