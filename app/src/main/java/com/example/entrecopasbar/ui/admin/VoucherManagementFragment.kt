package com.example.entrecopasbar.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.entrecopasbar.adapters.VoucherAdminAdapter
import com.example.entrecopasbar.data.local.db.AppDatabase
import com.example.entrecopasbar.databinding.FragmentVoucherManagementBinding
import kotlinx.coroutines.launch

/**
 * Pantalla para que el administrador supervise todas las ventas realizadas.
 * Aquí listo todos los vouchers emitidos por mi sistema.
 */
class VoucherManagementFragment : Fragment() {

    private var _binding: FragmentVoucherManagementBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentVoucherManagementBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = VoucherAdminAdapter { ordenId -> navigateToDetail(ordenId) }
        binding.recyclerViewVouchers.apply {
            layoutManager = LinearLayoutManager(requireContext())
            this.adapter = adapter
        }

        val ordenDao = AppDatabase.getDatabase(requireContext()).ordenDao()

        viewLifecycleOwner.lifecycleScope.launch {
            // Me traigo todas las órdenes junto con la información de los usuarios que las realizaron
            ordenDao.getAllWithUser().collect { vouchers ->
                adapter.submitList(vouchers)
                binding.tvEmptyVouchers.isVisible = vouchers.isEmpty()
            }
        }
    }

    private fun navigateToDetail(ordenId: Int) {
        parentFragmentManager.beginTransaction()
            .replace(com.example.entrecopasbar.R.id.admin_fragment_container, AdminVoucherDetailFragment.newInstance(ordenId))
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}