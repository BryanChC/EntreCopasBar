package com.example.entrecopasbar.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.entrecopasbar.R
import com.example.entrecopasbar.data.local.db.AppDatabase
import com.example.entrecopasbar.data.local.entities.Producto
import com.example.entrecopasbar.databinding.FragmentProductManagementBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Fragmento encargado de la gestión del catálogo de productos.
 * Permite al administrador añadir nuevos productos, editar los actuales o eliminarlos.
 */
class ProductManagementFragment : Fragment() {

    private var _binding: FragmentProductManagementBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProductManagementViewModel by viewModels {
        ProductManagementViewModelFactory(AppDatabase.getDatabase(requireContext()).productoDao())
    }
    private lateinit var productAdapter: ProductAdminAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProductManagementBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeProducts()
        binding.fabAddProduct.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.admin_fragment_container, EditProductFragment.newInstance(-1)) 
                .addToBackStack(null)
                .commit()
        }
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdminAdapter(
            onEditClick = { producto ->
                parentFragmentManager.beginTransaction()
                    .replace(R.id.admin_fragment_container, EditProductFragment.newInstance(producto.id))
                    .addToBackStack(null)
                    .commit()
            },
            onDeleteClick = { producto -> showDeleteConfirmationDialog(producto) }
        )
        binding.recyclerViewProducts.adapter = productAdapter
    }

    private fun observeProducts() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.allProducts.collectLatest { products ->
                productAdapter.submitList(products)
                binding.progressBar.isVisible = false
            }
        }
    }

    private fun showDeleteConfirmationDialog(producto: Producto) {
        AlertDialog.Builder(requireContext())
            .setTitle("Confirmar Eliminación")
            .setMessage("¿Estás seguro de que deseas eliminar el producto '${producto.nombre}'?")
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.deleteProduct(producto)
                Toast.makeText(requireContext(), "'${producto.nombre}' eliminado.", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}