package com.example.entrecopasbar.ui.admin

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.entrecopasbar.adapters.MesaAdapter
import com.example.entrecopasbar.data.local.entities.Mesa
import com.example.entrecopasbar.databinding.FragmentTableManagementBinding
import kotlinx.coroutines.launch

/**
 * En esta pantalla permito al administrador ver todas las mesas del establecimiento.
 * Aquí se pueden agregar nuevas mesas, editar las existentes o eliminarlas si es necesario.
 */
class TableManagementFragment : Fragment() {

    private var _binding: FragmentTableManagementBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TableManagementViewModel by viewModels()
    private lateinit var mesaAdapter: MesaAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTableManagementBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mesaAdapter = MesaAdapter(
            onTableClicked = { mesa ->
                // Mando al administrador a la pantalla de edición de mesa
                val intent = Intent(requireContext(), AgregarMesaActivity::class.java).apply {
                    putExtra("mesa_id", mesa.id)
                }
                startActivity(intent)
            },
            onTableLongClicked = { mesa ->
                showDeleteConfirmationDialog(mesa)
            }
        )
        binding.recyclerViewMesas.layoutManager = LinearLayoutManager(context)
        binding.recyclerViewMesas.adapter = mesaAdapter

        viewLifecycleOwner.lifecycleScope.launch {
            // Me quedo escuchando los cambios en la lista de mesas para mantener la UI al día
            viewModel.allTables.collect { mesas ->
                mesaAdapter.submitList(mesas)
            }
        }

        binding.fabAgregarMesa.setOnClickListener {
            val intent = Intent(requireContext(), AgregarMesaActivity::class.java)
            startActivity(intent)
        }
    }

    /**
     * Muestro una advertencia antes de borrar una mesa para evitar accidentes.
     */
    private fun showDeleteConfirmationDialog(mesa: Mesa) {
        AlertDialog.Builder(requireContext())
            .setTitle("Eliminar Mesa")
            .setMessage("¿Estás seguro de que deseas eliminar la Mesa N° ${mesa.numeroMesa}?")
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.deleteTable(mesa)
                Toast.makeText(context, "Mesa eliminada", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}