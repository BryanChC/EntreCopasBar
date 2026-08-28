package com.example.entrecopasbar.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.entrecopasbar.data.local.entities.Usuario
import com.example.entrecopasbar.databinding.ItemUserAdminBinding

/**
 * Adaptador para listar y gestionar los usuarios registrados en el sistema.
 */
class UserAdminAdapter(
    private val onEditClick: (Usuario) -> Unit,
    private val onDeleteClick: (Usuario) -> Unit
) : ListAdapter<Usuario, UserAdminAdapter.UserViewHolder>(UserDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemUserAdminBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(getItem(position), onEditClick, onDeleteClick)
    }

    class UserViewHolder(private val binding: ItemUserAdminBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(usuario: Usuario, onEditClick: (Usuario) -> Unit, onDeleteClick: (Usuario) -> Unit) {
            binding.tvUserName.text = usuario.nombre
            binding.tvUserEmail.text = usuario.email
            binding.btnEditUser.setOnClickListener { onEditClick(usuario) }
            binding.btnDeleteUser.setOnClickListener { onDeleteClick(usuario) }
        }
    }

    private class UserDiffCallback : DiffUtil.ItemCallback<Usuario>() {
        override fun areItemsTheSame(oldItem: Usuario, newItem: Usuario): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Usuario, newItem: Usuario): Boolean = oldItem == newItem
    }
}