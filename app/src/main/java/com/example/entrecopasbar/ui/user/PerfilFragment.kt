package com.example.entrecopasbar.ui.user

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.entrecopasbar.R
import com.example.entrecopasbar.data.local.entities.Usuario
import com.example.entrecopasbar.databinding.FragmentPerfilBinding

/**
 * En esta pantalla permito al usuario ver y editar su información personal.
 * Aquí manejo la actualización de datos en mi perfil.
 */
class PerfilFragment : Fragment() {

    private var _binding: FragmentPerfilBinding? = null
    private val binding get() = _binding!!

    private val userViewModel: UserViewModel by activityViewModels()
    private var usuarioActual: Usuario? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPerfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupObservers()
        setupListeners()
    }

    private fun setupObservers() {
        // Cargo los datos actuales de mi usuario desde el ViewModel
        userViewModel.usuarioActual.observe(viewLifecycleOwner) { usuario ->
            if (usuario != null) {
                usuarioActual = usuario
                rellenarDatosUsuario(usuario)
            }
        }
    }

    private fun rellenarDatosUsuario(usuario: Usuario) {
        binding.etProfileNombre.setText(usuario.nombre)
        binding.etProfileApellido.setText(usuario.apellido)
        binding.etProfileEmail.setText(usuario.email)
        binding.etProfilePassword.setText(usuario.pass)
    }

    private fun setupListeners() {
        binding.btnSaveChanges.setOnClickListener {
            guardarCambios()
        }
    }

    /**
     * Valido los datos ingresados y, si todo está bien, pido al ViewModel
     * que actualice mi información en la base de datos local.
     */
    private fun guardarCambios() {
        val usuarioParaActualizar = usuarioActual?.copy()
        if (usuarioParaActualizar == null) {
            Toast.makeText(requireContext(), R.string.profile_update_error, Toast.LENGTH_SHORT).show()
            return
        }

        val nombre = binding.etProfileNombre.text.toString().trim()
        val apellido = binding.etProfileApellido.text.toString().trim()
        val email = binding.etProfileEmail.text.toString().trim()
        val password = binding.etProfilePassword.text.toString()

        if (nombre.isBlank() || apellido.isBlank() || email.isBlank() || password.isBlank()) {
            Toast.makeText(requireContext(), "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show()
            return
        }

        usuarioParaActualizar.nombre = nombre
        usuarioParaActualizar.apellido = apellido
        usuarioParaActualizar.email = email
        usuarioParaActualizar.pass = password

        userViewModel.actualizarUsuario(usuarioParaActualizar)
        Toast.makeText(requireContext(), R.string.profile_update_success, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}