package com.gestorAhorros.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gestorAhorros.GestorAhorrosApp
import com.gestorAhorros.data.local.SessionManager
import com.gestorAhorros.databinding.ActivityRegisterBinding
import com.gestorAhorros.repository.AuthRepository
import com.gestorAhorros.ui.dashboard.DashboardActivity

/**
 * Pantalla de registro de nuevo usuario.
 */
class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    private val session by lazy { SessionManager(this) }

    private val viewModel: AuthViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val db = (application as GestorAhorrosApp).database
                @Suppress("UNCHECKED_CAST")
                return AuthViewModel(
                    AuthRepository(db.userDao(), session)
                ) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarListeners()
        observarViewModel()
    }

    private fun configurarListeners() {
        binding.btnRegistrar.setOnClickListener {
            val nombre    = binding.etNombre.text.toString().trim()
            val apellidos = binding.etApellidos.text.toString().trim()
            val email     = binding.etEmail.text.toString().trim()
            val password  = binding.etPassword.text.toString()
            val confirm   = binding.etPasswordConfirm.text.toString()

            var hayError = false

            if (nombre.isEmpty()) {
                binding.tilNombre.error = "El nombre es obligatorio"; hayError = true
            } else binding.tilNombre.error = null

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.tilEmail.error = "Email inválido"; hayError = true
            } else binding.tilEmail.error = null

            if (password.length < 6) {
                binding.tilPassword.error = "Mínimo 6 caracteres"; hayError = true
            } else binding.tilPassword.error = null

            if (password != confirm) {
                binding.tilPasswordConfirm.error = "Las contraseñas no coinciden"; hayError = true
            } else binding.tilPasswordConfirm.error = null

            if (!hayError) viewModel.register(nombre, apellidos, email, password)
        }

        binding.tvVolver.setOnClickListener { finish() }
    }

    private fun observarViewModel() {
        viewModel.cargando.observe(this) { cargando ->
            binding.progressBar.visibility = if (cargando) View.VISIBLE else View.GONE
            binding.btnRegistrar.isEnabled = !cargando
        }

        viewModel.authResult.observe(this) { result ->
            result.fold(
                onSuccess = {
                    Toast.makeText(this, "¡Bienvenido/a! Cuenta creada con éxito.", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, DashboardActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                },
                onFailure = { e ->
                    Toast.makeText(this, e.message ?: "Error en el registro", Toast.LENGTH_LONG).show()
                }
            )
        }
    }
}
