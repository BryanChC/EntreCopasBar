package com.example.entrecopasbar.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.entrecopasbar.R
import com.example.entrecopasbar.databinding.FragmentAdminMenuBinding

/**
 * Soy el menú principal para los administradores.
 * Desde aquí permito navegar a la gestión de usuarios, productos, mesas,
 * establecimientos y el historial de vouchers.
 */
class AdminMenuFragment : Fragment() {

    private var _binding: FragmentAdminMenuBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardManageUsers.setOnClickListener { navigateTo(UserManagementFragment()) }
        binding.cardManageProducts.setOnClickListener { navigateTo(ProductManagementFragment()) }
        binding.cardManageTables.setOnClickListener { navigateTo(TableManagementFragment()) }
        binding.cardManageEstablishments.setOnClickListener { navigateTo(EstablishmentManagementFragment()) }
        binding.cardManageVouchers.setOnClickListener { navigateTo(VoucherManagementFragment()) }
    }

    private fun navigateTo(fragment: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.admin_fragment_container, fragment)
            .addToBackStack(null) 
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}