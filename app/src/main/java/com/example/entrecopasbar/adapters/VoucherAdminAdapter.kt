package com.example.entrecopasbar.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.entrecopasbar.data.local.model.OrdenWithUser
import com.example.entrecopasbar.databinding.ItemVoucherAdminBinding

/**
 * Adaptador para que el administrador pueda ver el historial de vouchers emitidos.
 */
class VoucherAdminAdapter(
    private val onItemClick: (Int) -> Unit
) : ListAdapter<OrdenWithUser, VoucherAdminAdapter.VoucherHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VoucherHolder {
        val binding = ItemVoucherAdminBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VoucherHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: VoucherHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class VoucherHolder(
        private val binding: ItemVoucherAdminBinding,
        private val onItemClick: (Int) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: OrdenWithUser) {
            binding.tvVoucherNro.text = "Voucher: ${item.orden.nroOrden}"
            binding.tvVoucherDate.text = "${item.orden.fechaOrden} - ${item.orden.horaOrden}"
            binding.tvVoucherClient.text = "Cliente: ${item.usuario.nombre} ${item.usuario.apellido}"
            binding.tvVoucherTotal.text = "Total: S/ %.2f".format(item.orden.total)
            binding.tvVoucherPayment.text = "Pago: ${item.orden.metodoPago}"

            binding.root.setOnClickListener { onItemClick(item.orden.id) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<OrdenWithUser>() {
        override fun areItemsTheSame(oldItem: OrdenWithUser, newItem: OrdenWithUser): Boolean {
            return oldItem.orden.id == newItem.orden.id
        }
        override fun areContentsTheSame(oldItem: OrdenWithUser, newItem: OrdenWithUser): Boolean {
            return oldItem == newItem
        }
    }
}