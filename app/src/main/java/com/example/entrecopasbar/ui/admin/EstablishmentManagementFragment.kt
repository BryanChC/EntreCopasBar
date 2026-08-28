package com.example.entrecopasbar.ui.admin

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.entrecopasbar.R
import com.example.entrecopasbar.adapters.EstablecimientoAdapter
import com.example.entrecopasbar.data.local.entities.Establecimiento
import com.example.entrecopasbar.databinding.FragmentEstablishmentManagementBinding
import kotlinx.coroutines.launch

/**
 * Pantalla para que el administrador gestione los distintos locales o sucursales del bar.
 * Aquí se pueden listar todos los establecimientos registrados en mi sistema.
 */
class EstablishmentManagementFragment : Fragment() {
    private var _binding: FragmentEstablishmentManagementBinding? = null
    private val binding get() = _binding!!
    private val viewModel: EstablecimientoViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentEstablishmentManagementBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = EstablecimientoAdapter(
            onClick = { establecimiento ->
                val bundle = bundleOf("ESTABLECIMIENTO_ID" to establecimiento.id)
                navigateTo(EditEstablishmentFragment().apply { arguments = bundle })
            },
            onLongClick = { establecimiento ->
                showDeleteConfirmationDialog(establecimiento)
            }
        )
        binding.recyclerViewEstablecimientos.adapter = adapter
        binding.recyclerViewEstablecimientos.layoutManager = LinearLayoutManager(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {
            // Recibo la lista actualizada de establecimientos desde mi ViewModel
            viewModel.todosLosEstablecimientos.collect { listaEstablecimientos ->
                adapter.submitList(listaEstablecimientos)
            }
        }

        binding.fabAgregarEstablecimiento.setOnClickListener {
            navigateTo(AddEstablishmentFragment())
        }
    }

    private fun navigateTo(fragment: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.admin_fragment_container, fragment)
            .addToBackStack(null) 
            .commit()
    }

    private fun showDeleteConfirmationDialog(establecimiento: Establecimiento) {
        AlertDialog.Builder(requireContext())
            .setTitle("Confirmar Borrado")
            .setMessage("¿Estás seguro de que quieres borrar el establecimiento: \"${establecimiento.descEstablecimiento}\"?")
            .setPositiveButton("Borrar") { _, _ ->
                viewModel.borrar(establecimiento)
                Toast.makeText(requireContext(), "Establecimiento eliminado", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}