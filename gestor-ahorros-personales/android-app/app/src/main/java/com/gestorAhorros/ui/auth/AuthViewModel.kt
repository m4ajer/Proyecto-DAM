package com.gestorAhorros.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gestorAhorros.data.model.User
import com.gestorAhorros.repository.AuthRepository
import kotlinx.coroutines.launch

/**
 * ViewModel compartido por LoginActivity y RegisterActivity.
 */
class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _authResult = MutableLiveData<Result<User>>()
    val authResult: LiveData<Result<User>> = _authResult

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    fun login(email: String, password: String) {
        _cargando.value = true
        viewModelScope.launch {
            _authResult.value = repository.login(email, password)
            _cargando.value = false
        }
    }

    fun register(nombre: String, apellidos: String, email: String, password: String) {
        _cargando.value = true
        viewModelScope.launch {
            _authResult.value = repository.register(nombre, apellidos, email, password)
            _cargando.value = false
        }
    }
}