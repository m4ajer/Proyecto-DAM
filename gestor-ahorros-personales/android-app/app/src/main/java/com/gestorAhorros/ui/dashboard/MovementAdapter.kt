package com.gestorAhorros.ui.dashboard

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.gestorAhorros.data.model.Movement
import com.gestorAhorros.databinding.ItemMovementBinding
import java.text.NumberFormat
import java.util.Locale

/**
 * Adaptador RecyclerView para la lista de movimientos.
 * Usa ListAdapter + DiffUtil para actualizaciones eficientes.
 */
class MovementAdapter(
    private val onEditar: (Movement) -> Unit,
    private val onEliminar: (Movement) -> Unit
) : ListAdapter<Movement, MovementAdapter.ViewHolder>(DiffCallback) {

    private val formatoMoneda = NumberFormat.getCurrencyInstance(Locale("es", "ES"))

    inner class ViewHolder(private val binding: ItemMovementBinding)
        : RecyclerView.ViewHolder(binding.root) {

        fun bind(movement: Movement) {
            binding.tvDescripcion.text  = movement.descripcion
            binding.tvCategoria.text    = movement.categoriaNombre ?: "—"
            binding.tvFecha.text        = movement.fecha

            val importeFormateado = formatoMoneda.format(movement.importe)
            if (movement.tipo == "INGRESO") {
                binding.tvImporte.text  = "+$importeFormateado"
                binding.tvImporte.setTextColor(Color.parseColor("#4CAF50"))
            } else {
                binding.tvImporte.text  = "-$importeFormateado"
                binding.tvImporte.setTextColor(Color.parseColor("#F44336"))
            }

            // Color del indicador lateral según categoría
            try {
                val color = movement.categoriaColor ?: "#607D8B"
                binding.viewIndicador.setBackgroundColor(Color.parseColor(color))
            } catch (_: Exception) {
                binding.viewIndicador.setBackgroundColor(Color.parseColor("#607D8B"))
            }

            binding.root.setOnClickListener { onEditar(movement) }
            binding.btnEliminar.setOnClickListener { onEliminar(movement) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMovementBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Movement>() {
        override fun areItemsTheSame(oldItem: Movement, newItem: Movement) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Movement, newItem: Movement) = oldItem == newItem
    }
}
