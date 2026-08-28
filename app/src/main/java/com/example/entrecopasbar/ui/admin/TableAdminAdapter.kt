package com.example.entrecopasbar.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.entrecopasbar.data.local.entities.Mesa
import com.example.entrecopasbar.databinding.ItemTableAdminBinding

/**
 * Adaptador para que el administrador gestione las mesas en una lista dedicada.
 */
class TableAdminAdapter(
    private val onEditClick: (Mesa) -> Unit,
    private val onDeleteClick: (Mesa) -> Unit
) : ListAdapter<Mesa, TableAdminAdapter.TableViewHolder>(TableDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TableViewHolder {
        val binding = ItemTableAdminBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TableViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TableViewHolder, position: Int) {
        holder.bind(getItem(position), onEditClick, onDeleteClick)
    }

    class TableViewHolder(private val binding: ItemTableAdminBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(mesa: Mesa, onEditClick: (Mesa) -> Unit, onDeleteClick: (Mesa) -> Unit) {
            binding.tvTableNumber.text = "Mesa N° ${mesa.numeroMesa}"
            binding.tvTableStatus.text = "Estado: ${mesa.estado} | Capacidad: ${mesa.capacidad}"
            binding.btnEditTable.setOnClickListener { onEditClick(mesa) }
            binding.btnDeleteTable.setOnClickListener { onDeleteClick(mesa) }
        }
    }

    private class TableDiffCallback : DiffUtil.ItemCallback<Mesa>() {
        override fun areItemsTheSame(oldItem: Mesa, newItem: Mesa): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Mesa, newItem: Mesa): Boolean = oldItem == newItem
    }
}