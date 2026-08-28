package com.example.entrecopasbar.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.entrecopasbar.R
import com.example.entrecopasbar.data.local.entities.CartItem
import com.example.entrecopasbar.data.local.model.CartItemWithProduct
import com.example.entrecopasbar.databinding.ItemCarritoBinding

/**
 * Adaptador para gestionar los elementos dentro del carrito de compras.
 * Aquí conecto las acciones de incrementar, disminuir o eliminar productos.
 */
class CarritoAdapter(
    private val onIncrease: (CartItemWithProduct) -> Unit,
    private val onDecrease: (CartItem) -> Unit,
    private val onRemove: (CartItem) -> Unit
) : ListAdapter<CartItemWithProduct, CarritoAdapter.CarritoViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarritoViewHolder {
        val binding = ItemCarritoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CarritoViewHolder(binding, onIncrease, onDecrease, onRemove)
    }

    override fun onBindViewHolder(holder: CarritoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class CarritoViewHolder(
        private val binding: ItemCarritoBinding,
        private val onIncrease: (CartItemWithProduct) -> Unit,
        private val onDecrease: (CartItem) -> Unit,
        private val onRemove: (CartItem) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(cartItemWithProduct: CartItemWithProduct) {
            val producto = cartItemWithProduct.producto
            val cartItem = cartItemWithProduct.cartItem

            binding.tvProductoNombre.text = producto.nombre
            binding.tvProductoPrecio.text = String.format(java.util.Locale.US, "S/. %.2f", producto.precio)
            binding.tvQuantity.text = cartItem.quantity.toString()

            Glide.with(itemView.context)
                .load(producto.imagen)
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_error)
                .into(binding.ivProductoImagen)

            binding.btnIncreaseQuantity.setOnClickListener { onIncrease(cartItemWithProduct) }
            binding.btnDecreaseQuantity.setOnClickListener { onDecrease(cartItem) }
            binding.btnRemoveItem.setOnClickListener { onRemove(cartItem) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<CartItemWithProduct>() {
        override fun areItemsTheSame(oldItem: CartItemWithProduct, newItem: CartItemWithProduct): Boolean {
            return oldItem.cartItem.idUsuario == newItem.cartItem.idUsuario &&
                   oldItem.cartItem.idProducto == newItem.cartItem.idProducto
        }
        override fun areContentsTheSame(oldItem: CartItemWithProduct, newItem: CartItemWithProduct): Boolean {
            return oldItem == newItem
        }
    }
}