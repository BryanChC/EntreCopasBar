package com.example.entrecopasbar.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.entrecopasbar.adapters.VoucherAdapter
import com.example.entrecopasbar.data.local.db.AppDatabase
import com.example.entrecopasbar.data.local.entities.CartItem
import com.example.entrecopasbar.data.local.model.CartItemWithProduct
import com.example.entrecopasbar.databinding.FragmentAdminVoucherDetailBinding
import kotlinx.coroutines.launch

/**
 * Fragmento para visualizar los detalles específicos de un voucher desde el panel de administrador.
 * Muestro qué productos se compraron, quién fue el cliente y el total de la operación.
 */
class AdminVoucherDetailFragment : Fragment() {

    private var _binding: FragmentAdminVoucherDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminVoucherDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val ordenId = arguments?.getInt("orden_id") ?: return
        loadOrderDetails(ordenId)
        binding.btnBack.setOnClickListener { parentFragmentManager.popBackStack() }
    }

    private fun loadOrderDetails(ordenId: Int) {
        val db = AppDatabase.getDatabase(requireContext())
        val ordenDao = db.ordenDao()
        val detalleDao = db.detalleOrdenDao()
        val usuarioDao = db.usuarioDao()

        viewLifecycleOwner.lifecycleScope.launch {
            val orden = ordenDao.getById(ordenId) ?: return@launch
            val usuario = usuarioDao.getUsuarioById(orden.idUsuario) ?: return@launch
            val detalles = detalleDao.getByOrdenIdWithProduct(ordenId)

            binding.tvAdminVoucherNro.text = "Nro: ${orden.nroOrden}"
            binding.tvAdminVoucherClient.text = "Cliente: ${usuario.nombre} ${usuario.apellido}"
            binding.tvAdminVoucherEmail.text = "Email: ${usuario.email}"
            binding.tvAdminVoucherDate.text = "Fecha: ${orden.fechaOrden} - ${orden.horaOrden}"
            binding.tvAdminVoucherTotal.text = "TOTAL: S/ %.2f".format(orden.total)

            val adapter = VoucherAdapter()
            binding.rvAdminVoucherItems.adapter = adapter
            
            // Transformo los detalles a un formato compatible con mi adaptador de vouchers
            val items = detalles.map { d ->
                CartItemWithProduct(
                    cartItem = CartItem(idUsuario = usuario.id, idProducto = d.producto.id, quantity = d.detalle.cantidad),
                    producto = d.producto
                )
            }
            adapter.submitList(items)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(ordenId: Int): AdminVoucherDetailFragment {
            return AdminVoucherDetailFragment().apply {
                arguments = Bundle().apply { putInt("orden_id", ordenId) }
            }
        }
    }
}