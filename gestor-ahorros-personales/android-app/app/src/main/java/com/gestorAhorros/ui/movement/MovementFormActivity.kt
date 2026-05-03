package com.gestorAhorros.ui.movement

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gestorAhorros.GestorAhorrosApp
import com.gestorAhorros.data.local.SessionManager
import com.gestorAhorros.data.model.Category
import com.gestorAhorros.databinding.ActivityMovementFormBinding
import com.gestorAhorros.repository.CategoryRepository
import com.gestorAhorros.repository.MovementRepository
import java.text.SimpleDateFormat
import java.util.*

/**
 * Formulario para crear o editar un movimiento.
 * Si se pasa EXTRA_MOVEMENT_ID en el Intent, se precarga el formulario para edición.
 */
class MovementFormActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_MOVEMENT_ID          = "movement_id"
        const val EXTRA_MOVEMENT_DESCRIPCION = "movement_descripcion"
        const val EXTRA_MOVEMENT_IMPORTE     = "movement_importe"
        const val EXTRA_MOVEMENT_TIPO        = "movement_tipo"
        const val EXTRA_MOVEMENT_FECHA       = "movement_fecha"
        const val EXTRA_MOVEMENT_NOTAS       = "movement_notas"
        const val EXTRA_MOVEMENT_CATEGORY_ID = "movement_category_id"
    }

    private lateinit var binding: ActivityMovementFormBinding
    private val session by lazy { SessionManager(this) }
    private var categorias: List<Category> = emptyList()
    private var movementId: Int = 0

    private val viewModel: MovementFormViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val db = (application as GestorAhorrosApp).database
                @Suppress("UNCHECKED_CAST")
                return MovementFormViewModel(
                    MovementRepository(db.movementDao()),
                    CategoryRepository(db.categoryDao()),
                    session.userId
                ) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMovementFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        movementId = intent.getIntExtra(EXTRA_MOVEMENT_ID, 0)
        val esEdicion = movementId > 0
        supportActionBar?.title = if (esEdicion) "Editar movimiento" else "Nuevo movimiento"

        configurarFechaPicker()
        observarViewModel()

        if (esEdicion) rellenarFormulario()

        binding.btnGuardar.setOnClickListener { guardar() }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }

    private fun rellenarFormulario() {
        with(intent) {
            binding.etDescripcion.setText(getStringExtra(EXTRA_MOVEMENT_DESCRIPCION))
            binding.etImporte.setText(getDoubleExtra(EXTRA_MOVEMENT_IMPORTE, 0.0).toString())
            binding.etFecha.setText(getStringExtra(EXTRA_MOVEMENT_FECHA))
            binding.etNotas.setText(getStringExtra(EXTRA_MOVEMENT_NOTAS))
            val tipo = getStringExtra(EXTRA_MOVEMENT_TIPO)
            if (tipo == "INGRESO") binding.rgTipo.check(binding.rbIngreso.id)
            else binding.rgTipo.check(binding.rbGasto.id)
        }
    }

    private fun configurarFechaPicker() {
        val hoy = Calendar.getInstance()
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        binding.etFecha.setText(fmt.format(hoy.time))

        binding.etFecha.setOnClickListener {
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    val cal = Calendar.getInstance()
                    cal.set(year, month, day)
                    binding.etFecha.setText(fmt.format(cal.time))
                },
                hoy.get(Calendar.YEAR),
                hoy.get(Calendar.MONTH),
                hoy.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun observarViewModel() {
        viewModel.categorias.observe(this) { lista ->
            categorias = lista
            val nombres = lista.map { it.nombre }
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, nombres)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerCategoria.adapter = adapter

            // Preseleccionar categoría si venimos de edición
            val catId = intent.getIntExtra(EXTRA_MOVEMENT_CATEGORY_ID, -1)
            if (catId > 0) {
                val pos = lista.indexOfFirst { it.id == catId }
                if (pos >= 0) binding.spinnerCategoria.setSelection(pos)
            }
        }

        viewModel.cargando.observe(this) { cargando ->
            binding.progressBar.visibility = if (cargando) View.VISIBLE else View.GONE
            binding.btnGuardar.isEnabled = !cargando
        }

        viewModel.resultado.observe(this) { result ->
            result.fold(
                onSuccess = {
                    Toast.makeText(this,
                        if (movementId > 0) "Movimiento actualizado" else "Movimiento guardado",
                        Toast.LENGTH_SHORT).show()
                    finish()
                },
                onFailure = { e ->
                    Toast.makeText(this, e.message, Toast.LENGTH_LONG).show()
                }
            )
        }
    }

    private fun guardar() {
        val descripcion = binding.etDescripcion.text.toString().trim()
        val importeStr  = binding.etImporte.text.toString().trim()
        val fecha       = binding.etFecha.text.toString().trim()
        val notas       = binding.etNotas.text.toString().trim()
        val tipo        = if (binding.rbIngreso.isChecked) "INGRESO" else "GASTO"

        // Validaciones
        if (descripcion.isEmpty()) { binding.tilDescripcion.error = "Obligatorio"; return }
        else binding.tilDescripcion.error = null

        val importe = importeStr.toDoubleOrNull()
        if (importe == null || importe <= 0) {
            binding.tilImporte.error = "Importe inválido (debe ser > 0)"; return
        } else binding.tilImporte.error = null

        if (categorias.isEmpty()) { Toast.makeText(this, "Cargando categorías…", Toast.LENGTH_SHORT).show(); return }

        val categoriaSeleccionada = categorias[binding.spinnerCategoria.selectedItemPosition]

        viewModel.guardar(
            id          = movementId,
            categoryId  = categoriaSeleccionada.id,
            descripcion = descripcion,
            importe     = importe,
            tipo        = tipo,
            fecha       = fecha,
            notas       = notas
        )
    }
}
