package com.example.entrecopasbar.ui.user

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.entrecopasbar.R
import com.example.entrecopasbar.adapters.VoucherAdapter
import com.example.entrecopasbar.databinding.FragmentVoucherBinding
import java.text.SimpleDateFormat
import java.util.*

/**
 * Esta pantalla muestra el comprobante de pago una vez que la compra ha sido exitosa.
 * Detallo los productos adquiridos, el total pagado y la información del cliente.
 */
class VoucherFragment : Fragment() {

    private var _binding: FragmentVoucherBinding? = null
    private val binding get() = _binding!!
    private val userViewModel: UserViewModel by activityViewModels()
    private val args: VoucherFragmentArgs by navArgs()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentVoucherBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val itemsComprados = args.items.toList() 
        val totalCompra = args.total.toDouble() 

        userViewModel.usuarioActual.observe(viewLifecycleOwner) { usuario ->
            usuario?.let {
                binding.tvVoucherClientName.text = getString(R.string.voucher_client, "${it.nombre} ${it.apellido}")
                binding.tvVoucherClientEmail.text = getString(R.string.voucher_email, it.email)
            }
        }
        
        binding.tvVoucherCardInfo.text = "Tarjeta vencimiento: ${args.expiryDate}"

        val dateFormat = SimpleDateFormat("dd 'de' MMMM, yyyy", Locale.getDefault())
        binding.tvVoucherDate.text = getString(R.string.voucher_date, dateFormat.format(Date()))

        if (itemsComprados.isNotEmpty()) {
            val adapter = VoucherAdapter()
            binding.rvVoucherItems.adapter = adapter
            adapter.submitList(itemsComprados)
        }

        binding.tvVoucherTotal.text = getString(R.string.voucher_total, totalCompra)

        binding.btnCloseVoucher.setOnClickListener {
            // Regreso a la tienda principal una vez que el usuario termina de ver su recibo
            findNavController().navigate(R.id.action_global_to_tienda)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}