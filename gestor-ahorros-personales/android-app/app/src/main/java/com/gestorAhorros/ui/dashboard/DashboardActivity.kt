package com.gestorAhorros.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gestorAhorros.GestorAhorrosApp
import com.gestorAhorros.R
import com.gestorAhorros.data.local.SessionManager
import com.gestorAhorros.data.model.Movement
import com.gestorAhorros.databinding.ActivityDashboardBinding
import com.gestorAhorros.repository.CategoryRepository
import com.gestorAhorros.repository.MovementRepository
import com.gestorAhorros.ui.auth.LoginActivity
import com.gestorAhorros.ui.movement.MovementFormActivity
import java.text.NumberFormat
import java.util.Locale

/**
 * Actividad principal (dashboard).
 * Muestra el balance del mes, ingresos, gastos y lista de movimientos recientes.
 */
class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var adapter: MovementAdapter

    private val session by lazy { SessionManager(this) }

    private val viewModel: DashboardViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val db = (application as GestorAhorrosApp).database
                @Suppress("UNCHECKED_CAST")
                return DashboardViewModel(
                    MovementRepository(db.movementDao()),
                    CategoryRepository(db.categoryDao()),
                    session.userId
                ) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Hola, ${session.nombre ?: "usuario"}"

        configurarRecyclerView()
        configurarListeners()
        observarViewModel()
    }

    override fun onResume() {
        super.onResume()
        // Recargar datos desde Room
        viewModel.cargarMovimientos()
    }

    private fun configurarRecyclerView() {
        adapter = MovementAdapter(
            onEditar  = { movement -> abrirFormulario(movement) },
            onEliminar = { movement -> confirmarEliminar(movement) }
        )
        binding.rvMovements.adapter = adapter
    }

    private fun configurarListeners() {
        binding.fabAddMovement.setOnClickListener { abrirFormulario(null) }
        binding.swipeRefresh.setOnRefreshListener { viewModel.sincronizar() }
    }

    private fun observarViewModel() {
        val fmt = NumberFormat.getCurrencyInstance(Locale("es", "ES"))

        viewModel.movimientos.observe(this) { lista ->
            adapter.submitList(lista)
            binding.tvSinMovimientos.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.totalIngresos.observe(this) { binding.tvIngresos.text = fmt.format(it) }
        viewModel.totalGastos.observe(this)   { binding.tvGastos.text   = fmt.format(it) }
        viewModel.balance.observe(this)        { binding.tvBalance.text  = fmt.format(it) }

        viewModel.cargando.observe(this) { binding.swipeRefresh.isRefreshing = it }

        viewModel.error.observe(this) { msg ->
            if (!msg.isNullOrBlank()) Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }
    }

    private fun abrirFormulario(movement: Movement?) {
        val intent = Intent(this, MovementFormActivity::class.java)
        if (movement != null) {
            intent.putExtra(MovementFormActivity.EXTRA_MOVEMENT_ID,          movement.id)
            intent.putExtra(MovementFormActivity.EXTRA_MOVEMENT_DESCRIPCION, movement.descripcion)
            intent.putExtra(MovementFormActivity.EXTRA_MOVEMENT_IMPORTE,     movement.importe)
            intent.putExtra(MovementFormActivity.EXTRA_MOVEMENT_TIPO,        movement.tipo)
            intent.putExtra(MovementFormActivity.EXTRA_MOVEMENT_FECHA,       movement.fecha)
            intent.putExtra(MovementFormActivity.EXTRA_MOVEMENT_NOTAS,       movement.notas)
            intent.putExtra(MovementFormActivity.EXTRA_MOVEMENT_CATEGORY_ID, movement.categoryId)
        }
        startActivity(intent)
    }

    private fun confirmarEliminar(movement: Movement) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar movimiento")
            .setMessage("¿Seguro que quieres eliminar \"${movement.descripcion}\"?")
            .setPositiveButton("Eliminar") { _, _ -> viewModel.eliminar(movement) }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_dashboard, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                // Cerrar sesión local
                session.cerrarSesion()
                val intent = Intent(this@DashboardActivity, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
