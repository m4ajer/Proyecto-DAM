package com.gestorAhorros.ui.dashboard

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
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
import java.time.LocalDate
import java.util.Calendar
import java.util.Locale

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

        setupToolbar()
        setupDrawer()
        configurarRecyclerView()
        configurarListeners()
        observarViewModel()
    }

    override fun onResume() {
        super.onResume()
        viewModel.cargarMovimientos()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Hola, ${session.nombre ?: "usuario"}"
            setDisplayHomeAsUpEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_menu)
        }
    }

    private fun setupDrawer() {
        binding.navigationView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    binding.drawerLayout.closeDrawers()
                    true
                }
                R.id.nav_perfil -> {
                    binding.drawerLayout.closeDrawers()
                    Toast.makeText(this, "Perfil", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_graficos -> {
                    binding.drawerLayout.closeDrawers()
                    Toast.makeText(this, "Graficos", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_logout -> {
                    binding.drawerLayout.closeDrawers()
                    cerrarSesion()
                    true
                }
                else -> false
            }
        }
    }

    private fun cerrarSesion() {
        session.cerrarSesion()
        val intent = Intent(this@DashboardActivity, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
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

        binding.chipUltimos30.setOnClickListener {
            viewModel.aplicarFiltro(FiltroFecha.Ultimos30Dias)
        }

        binding.chipFechaPersonalizada.setOnClickListener {
            mostrarDatePicker()
        }
    }

    private fun mostrarDatePicker() {
        val hoy = LocalDate.now()
        val picker = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val fecha = LocalDate.of(year, month + 1, dayOfMonth).toString()
                viewModel.aplicarFiltro(FiltroFecha.FechaPersonalizada(fecha))
            },
            hoy.year,
            hoy.monthValue - 1,
            hoy.dayOfMonth
        )
        picker.datePicker.maxDate = Calendar.getInstance().timeInMillis
        picker.setOnCancelListener {
            // Si cancela, vuelve a seleccionar "Últimos 30 días"
            binding.chipUltimos30.isChecked = true
            viewModel.aplicarFiltro(FiltroFecha.Ultimos30Dias)
        }
        picker.show()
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

        viewModel.filtroActual.observe(this) { filtro ->
            when (filtro) {
                is FiltroFecha.Ultimos30Dias -> {
                    binding.tvPeriodoBalance.text = "Últimos 30 días"
                    binding.chipUltimos30.isChecked = true
                }
                is FiltroFecha.FechaPersonalizada -> {
                    binding.tvPeriodoBalance.text = filtro.fecha
                    binding.chipFechaPersonalizada.isChecked = true
                }
            }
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
            .setMessage("Seguro que quieres eliminar \"${movement.descripcion}\"?")
            .setPositiveButton("Eliminar") { _, _ -> viewModel.eliminar(movement) }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        binding.drawerLayout.openDrawer(binding.navigationView)
        return true
    }
}
