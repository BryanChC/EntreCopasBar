package com.example.entrecopasbar.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.entrecopasbar.data.local.entities.Establecimiento
import com.example.entrecopasbar.databinding.FragmentEditEstablishmentBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Pantalla para editar los detalles de un establecimiento ya registrado.
 */
class EditEstablishmentFragment : Fragment() {

    private var _binding: FragmentEditEstablishmentBinding? = null
    private val binding get() = _binding!!
    private val viewModel: EstablecimientoViewModel by viewModels()
    private var establecimientoId: Int = -1
    private var establecimientoActual: Establecimiento? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        establecimientoId = arguments?.getInt("ESTABLECIMIENTO_ID") ?: -1
        if (establecimientoId == -1) {
            Toast.makeText(requireContext(), "Error: No se encontró el establecimiento", Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentEditEstablishmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            // Busco el establecimiento en la lista actual cargada por el ViewModel
            val lista = viewModel.todosLosEstablecimientos.first { it.isNotEmpty() }
            establecimientoActual = lista.find { it.id == establecimientoId }

            establecimientoActual?.let {
                binding.etEstablecimientoNombre.setText(it.descEstablecimiento)
                binding.etEstablecimientoDireccion.setText(it.direccion)
                binding.etEstablecimientoAforo.setText(it.aforo.toString())
            }
        }

        binding.btnGuardarCambios.setOnClickListener {
            if (establecimientoActual == null) return@setOnClickListener

            val nombre = binding.etEstablecimientoNombre.text.toString().trim()
            val direccion = binding.etEstablecimientoDireccion.text.toString().trim()
            val aforoStr = binding.etEstablecimientoAforo.text.toString().trim()

            if (nombre.isBlank() || direccion.isBlank() || aforoStr.isBlank()) {
                Toast.makeText(requireContext(), "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val aforo = aforoStr.toIntOrNull()
            if (aforo == null || aforo <= 0) {
                Toast.makeText(requireContext(), "El aforo debe ser un número positivo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val establecimientoActualizado = establecimientoActual!!.copy(
                descEstablecimiento = nombre,
                direccion = direccion,
                aforo = aforo
            )
            viewModel.actualizar(establecimientoActualizado)
            Toast.makeText(requireContext(), "Establecimiento actualizado", Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}