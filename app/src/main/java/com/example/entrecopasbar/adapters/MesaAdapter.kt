package com.example.entrecopasbar.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.entrecopasbar.data.local.entities.Mesa
import com.example.entrecopasbar.databinding.ItemMesaBinding

/**
 * Adaptador para listar las mesas en la interfaz de administración.
 * Permite interactuar con cada mesa mediante clics simples o prolongados.
 */
class MesaAdapter(
    private val onTableClicked: (Mesa) -> Unit,
    private val onTableLongClicked: (Mesa) -> Unit
) : RecyclerView.Adapter<MesaAdapter.MesaViewHolder>() {

    private var mesas: List<Mesa> = emptyList()

    class MesaViewHolder(private val binding: ItemMesaBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(mesa: Mesa) {
            binding.tvNroMesa.text = "Mesa N°: ${mesa.numeroMesa}"
            binding.tvDescMesa.text = "Capacidad: ${mesa.capacidad} personas"
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MesaViewHolder {
        val binding = ItemMesaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MesaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MesaViewHolder, position: Int) {
        val mesaActual = mesas[position]
        holder.bind(mesaActual) 

        holder.itemView.setOnClickListener { onTableClicked(mesaActual) }
        holder.itemView.setOnLongClickListener {
            onTableLongClicked(mesaActual)
            true 
        }
    }

    override fun getItemCount(): Int = mesas.size

    fun submitList(newMesas: List<Mesa>) {
        mesas = newMesas
        notifyDataSetChanged() 
    }
}