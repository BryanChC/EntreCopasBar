package com.example.entrecopasbar.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.entrecopasbar.R
import com.example.entrecopasbar.data.local.entities.Producto
import com.example.entrecopasbar.databinding.ItemProductoGridBinding

/**
 * Adaptador para mostrar mis productos en una cuadrícula.
 * Manejo la carga de imágenes con Glide y las acciones de favoritos y carrito.
 */
class ProductoAdapter(
    private val onAddToCartClick: (Producto) -> Unit,
    private val onFavoriteClick: (Producto) -> Unit
) : ListAdapter<Pair<Producto, Boolean>, ProductoAdapter.ProductoViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductoViewHolder {
        val binding = ItemProductoGridBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductoViewHolder(binding, onAddToCartClick, onFavoriteClick)
    }

    override fun onBindViewHolder(holder: ProductoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ProductoViewHolder(
        private val binding: ItemProductoGridBinding,
        private val onAddToCartClick: (Producto) -> Unit,
        private val onFavoriteClick: (Producto) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(productoConFavorito: Pair<Producto, Boolean>) {
            val producto = productoConFavorito.first
            val esFavorito = productoConFavorito.second

            binding.tvProductoNombre.text = producto.nombre
            binding.tvProductoPrecio.text = String.format("S/. %.2f", producto.precio)

            Glide.with(itemView.context)
                .load(producto.imagen) 
                .placeholder(R.drawable.ic_placeholder)
                .centerCrop()
                .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.ALL)
                .error(R.drawable.ic_error) 
                .into(binding.ivProductoImagen)

            val favoriteIcon = if (esFavorito) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_border
            binding.btnFavorite.setImageResource(favoriteIcon)

            binding.btnAddToCart.setOnClickListener { onAddToCartClick(producto) }
            binding.btnFavorite.setOnClickListener { onFavoriteClick(producto) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Pair<Producto, Boolean>>() {
        override fun areItemsTheSame(oldItem: Pair<Producto, Boolean>, newItem: Pair<Producto, Boolean>): Boolean {
            return oldItem.first.id == newItem.first.id
        }
        override fun areContentsTheSame(oldItem: Pair<Producto, Boolean>, newItem: Pair<Producto, Boolean>): Boolean {
            return oldItem == newItem
        }
    }
}