package com.example.entrecopasbar.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.entrecopasbar.R
import com.example.entrecopasbar.data.local.entities.Producto
import com.example.entrecopasbar.databinding.ItemProductAdminBinding
import java.util.Locale

/**
 * Adaptador específico para la gestión de productos por parte del administrador.
 * Muestra una lista detallada con opciones para editar o eliminar cada ítem del catálogo.
 */
class ProductAdminAdapter(
    private val onEditClick: (Producto) -> Unit,
    private val onDeleteClick: (Producto) -> Unit
) : ListAdapter<Producto, ProductAdminAdapter.ProductViewHolder>(ProductDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductAdminBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position), onEditClick, onDeleteClick)
    }

    class ProductViewHolder(private val binding: ItemProductAdminBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(producto: Producto, onEditClick: (Producto) -> Unit, onDeleteClick: (Producto) -> Unit) {
            binding.tvProductName.text = producto.nombre
            binding.tvProductPrice.text = String.format(Locale.US, "S/ %.2f", producto.precio)
            binding.tvProductStock.text = "Stock: ${producto.stock}"

            Glide.with(itemView.context)
                .load(producto.imagen) 
                .placeholder(R.drawable.ic_placeholder) 
                .error(R.drawable.ic_error) 
                .into(binding.ivProductImage)

            binding.btnEditProduct.setOnClickListener { onEditClick(producto) }
            binding.btnDeleteProduct.setOnClickListener { onDeleteClick(producto) }
        }
    }

    private class ProductDiffCallback : DiffUtil.ItemCallback<Producto>() {
        override fun areItemsTheSame(oldItem: Producto, newItem: Producto): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Producto, newItem: Producto): Boolean = oldItem == newItem
    }
}