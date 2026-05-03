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
import com.gestorAhorros.databinding.ActivityLoginBinding
import com.gestorAhorros.repository.AuthRepository
import com.gestorAhorros.ui.dashboard.DashboardActivity

/**
 * Pantalla de inicio de sesión.
 * Valida los campos, llama al ViewModel y navega al Dashboard si el login es exitoso.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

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
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarListeners()
        observarViewModel()
    }

    private fun configurarListeners() {
        binding.btnLogin.setOnClickListener {
            val email    = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()

            // Validaciones básicas en cliente
            if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.tilEmail.error = "Introduce un email válido"
                return@setOnClickListener
            }
            if (password.length < 6) {
                binding.tilPassword.error = "La contraseña debe tener al menos 6 caracteres"
                return@setOnClickListener
            }

            binding.tilEmail.error    = null
            binding.tilPassword.error = null
            viewModel.login(email, password)
        }

        binding.tvIrRegistro.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun observarViewModel() {
        viewModel.cargando.observe(this) { cargando ->
            binding.progressBar.visibility = if (cargando) View.VISIBLE else View.GONE
            binding.btnLogin.isEnabled = !cargando
        }

        viewModel.authResult.observe(this) { result ->
            result.fold(
                onSuccess = {
                    val intent = Intent(this, DashboardActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                },
                onFailure = { e ->
                    Toast.makeText(this, e.message ?: "Error de acceso", Toast.LENGTH_LONG).show()
                }
            )
        }
    }
}
