package com.gestorAhorros.ui.auth

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.gestorAhorros.data.local.SessionManager
import com.gestorAhorros.ui.dashboard.DashboardActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Actividad de splash.
 * Muestra el logo brevemente y decide si ir a Login o Dashboard.
 */
@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val session = SessionManager(this)

        lifecycleScope.launch {
            delay(1200) // splash mínimo de 1,2 segundos

            if (session.isLoggedIn) {
                // Usuario tiene sesión activa - ir al Dashboard
                startActivity(Intent(this@SplashActivity, DashboardActivity::class.java))
            } else {
                // No hay sesión - ir a Login
                startActivity(Intent(this@SplashActivity, LoginActivity::class.java))
            }
            finish()
        }
    }
}
