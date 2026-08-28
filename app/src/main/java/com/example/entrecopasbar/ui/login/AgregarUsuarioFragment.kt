package com.example.entrecopasbar.ui.login

import android.R
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.entrecopasbar.data.local.db.AppDatabase
import com.example.entrecopasbar.data.local.entities.Usuario
import com.example.entrecopasbar.databinding.FragmentAgregarUsuarioBinding
import com.google.android.material.datepicker.MaterialDatePicker
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AgregarUsuarioFragment : Fragment() {

    private var _binding: FragmentAgregarUsuarioBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LoginViewModel by viewModels {
        LoginViewModelFactory(AppDatabase.Companion.getDatabase(requireContext()).usuarioDao())
    }

    private var selectedDate: Date? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAgregarUsuarioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupGenderDropdown()
        setupListeners()
    }

    private fun setupGenderDropdown() {
        val generos = listOf("Masculino", "Femenino", "Otro")
        val adapter = ArrayAdapter(requireContext(), R.layout.simple_dropdown_item_1line, generos)
        binding.acGenero.setAdapter(adapter)
    }

    private fun setupListeners() {
        binding.btnClose.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.tilFechaNacimiento.setEndIconOnClickListener {
            showDatePicker()
        }

        binding.etFechaNacimiento.setOnClickListener {
            showDatePicker()
        }

        binding.btnRegisterSubmit.setOnClickListener {
            if (validateForm()) {
                registerUser()
            }
        }
    }

    private fun showDatePicker() {
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Selecciona tu fecha de nacimiento")
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            selectedDate = Date(selection)
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            binding.etFechaNacimiento.setText(dateFormat.format(selectedDate!!))
            binding.tilFechaNacimiento.error = null 
        }

        datePicker.show(parentFragmentManager, "DATE_PICKER")
    }

    private fun validateForm(): Boolean {
        binding.tilNombre.error = null
        binding.tilApellido.error = null
        binding.tilFechaNacimiento.error = null
        binding.tilGenero.error = null
        binding.tilEmailRegister.error = null
        binding.tilPasswordRegister.error = null
        binding.tilPasswordConfirm.error = null

        var isValid = true

        if (binding.etNombre.text.isNullOrBlank()) {
            binding.tilNombre.error = "El nombre es requerido"
            isValid = false
        }
        if (binding.etApellido.text.isNullOrBlank()) {
            binding.tilApellido.error = "El apellido es requerido"
            isValid = false
        }
        if (selectedDate == null) {
            binding.tilFechaNacimiento.error = "La fecha es requerida"
            isValid = false
        }
        if (binding.acGenero.text.isNullOrBlank()) {
            binding.tilGenero.error = "El género es requerido"
            isValid = false
        }
        if (binding.etEmailRegister.text.isNullOrBlank()) {
            binding.tilEmailRegister.error = "El email es requerido"
            isValid = false
        }
        if (binding.etPasswordRegister.text.isNullOrBlank()) {
            binding.tilPasswordRegister.error = "La contraseña es requerida"
            isValid = false
        }
        if (binding.etPasswordConfirm.text.toString() != binding.etPasswordRegister.text.toString()) {
            binding.tilPasswordConfirm.error = "Las contraseñas no coinciden"
            isValid = false
        }

        return isValid
    }

    private fun registerUser() {
        val newUser = Usuario(
            nombre = binding.etNombre.text.toString().trim(),
            apellido = binding.etApellido.text.toString().trim(),
            email = binding.etEmailRegister.text.toString().trim(),
            pass = binding.etPasswordRegister.text.toString(),
            fechaNacimiento = selectedDate!!, 
            genero = binding.acGenero.text.toString(),
            idEstablecimiento = 1, 
            idRol = 2 
        )

        lifecycleScope.launch {
            AppDatabase.Companion.getDatabase(requireContext()).usuarioDao().insert(newUser)
            Toast.makeText(requireContext(), "¡Usuario registrado con éxito!", Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack() 
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}