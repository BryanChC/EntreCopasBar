package com.example.entrecopasbar.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.entrecopasbar.data.local.model.CartItemWithProduct
import com.example.entrecopasbar.databinding.ItemVoucherBinding

/**
 * Adaptador para mostrar los productos en el recibo de compra (Voucher).
 */
class VoucherAdapter : ListAdapter<CartItemWithProduct, VoucherAdapter.VoucherViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VoucherViewHolder {
        val binding = ItemVoucherBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VoucherViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VoucherViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class VoucherViewHolder(private val binding: ItemVoucherBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: CartItemWithProduct) {
            val subtotal = item.cartItem.quantity * item.producto.precio
            binding.tvVoucherItemName.text = item.producto.nombre
            binding.tvVoucherItemQuantity.text = "x${item.cartItem.quantity}"
            binding.tvVoucherItemSubtotal.text = String.format("S/. %.2f", subtotal)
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