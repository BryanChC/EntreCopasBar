package com.example.entrecopasbar.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.entrecopasbar.data.local.entities.Establecimiento
import com.example.entrecopasbar.databinding.ItemEstablecimientoAdminBinding

/**
 * Adaptador para gestionar los establecimientos en el panel administrativo.
 */
class EstablecimientoAdapter(
    private val onClick: (Establecimiento) -> Unit,
    private val onLongClick: (Establecimiento) -> Unit
) : ListAdapter<Establecimiento, EstablecimientoAdapter.EstablecimientoViewHolder>(DiffCallback) {

    class EstablecimientoViewHolder(private val binding: ItemEstablecimientoAdminBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(establecimiento: Establecimiento) {
            binding.tvEstablecimientoNombre.text = establecimiento.descEstablecimiento
            binding.tvEstablecimientoDireccion.text = establecimiento.direccion
            binding.tvAforoValor.text = establecimiento.aforo.toString()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EstablecimientoViewHolder {
        val binding = ItemEstablecimientoAdminBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EstablecimientoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EstablecimientoViewHolder, position: Int) {
        val establecimiento = getItem(position)
        holder.bind(establecimiento)
        holder.itemView.setOnClickListener { onClick(establecimiento) }
        holder.itemView.setOnLongClickListener {
            onLongClick(establecimiento)
            true
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Establecimiento>() {
        override fun areItemsTheSame(oldItem: Establecimiento, newItem: Establecimiento): Boolean {
            return oldItem.id == newItem.id
        }
        override fun areContentsTheSame(oldItem: Establecimiento, newItem: Establecimiento): Boolean {
            return oldItem == newItem
        }
    }
}