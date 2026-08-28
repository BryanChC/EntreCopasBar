package com.example.entrecopasbar.ui.admin

import android.app.DatePickerDialog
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
import com.example.entrecopasbar.databinding.FragmentEditUserBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Pantalla para editar la información de un usuario existente o agregar uno nuevo.
 * Aquí manejo el formulario con los datos personales, el rol y la asignación a un local.
 */
class EditUserFragment : Fragment() {

    private var _binding: FragmentEditUserBinding? = null
    private val binding get() = _binding!!
    private val viewModel: UserManagementViewModel by viewModels {
        UserManagementViewModelFactory(AppDatabase.getDatabase(requireContext()).usuarioDao())
    }
    private var userId: Int = -1
    private var currentUser: Usuario? = null
    private val calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let { userId = it.getInt(ARG_USER_ID) }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentEditUserBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupDropdowns()
        setupDatePicker()

        if (userId == -1) {
            binding.tvEditUserTitle.text = "Agregar Nuevo Usuario"
            binding.tilUserPass.hint = "Contraseña"
        } else {
            binding.tvEditUserTitle.text = "Editar Usuario"
            binding.tilUserPass.hint = "Nueva Contraseña (opcional)"
            loadUserData()
        }

        binding.btnSaveUser.setOnClickListener { saveUserChanges() }
        binding.btnCancelUser.setOnClickListener { parentFragmentManager.popBackStack() }
    }

    private fun setupDatePicker() {
        val dateSetListener = DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            updateDateInView(calendar.time)
        }
        binding.etUserFechaNacimiento.setOnClickListener {
            DatePickerDialog(requireContext(), dateSetListener, calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }
    }

    private fun updateDateInView(date: Date) {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.US)
        binding.etUserFechaNacimiento.setText(sdf.format(date))
    }

    private fun setupDropdowns() {
        val generos = listOf("Masculino", "Femenino", "Otro")
        binding.acUserGenero.setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, generos))

        val roles = listOf("Admin", "Cliente")
        binding.acUserRol.setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, roles))
    }

    private fun loadUserData() {
        if (userId == -1) return
        lifecycleScope.launch(Dispatchers.IO) {
            currentUser = AppDatabase.getDatabase(requireContext()).usuarioDao().getUsuarioById(userId)
            withContext(Dispatchers.Main) {
                currentUser?.let { populateForm(it) }
            }
        }
    }

    private fun populateForm(usuario: Usuario) {
        binding.etUserNombre.setText(usuario.nombre)
        binding.etUserApellido.setText(usuario.apellido)
        binding.etUserEmail.setText(usuario.email)
        updateDateInView(usuario.fechaNacimiento)
        calendar.time = usuario.fechaNacimiento
        binding.acUserGenero.setText(usuario.genero, false)
        binding.etUserIdEstablecimiento.setText(usuario.idEstablecimiento.toString())

        val rolName = if (usuario.idRol == 1) "Admin" else "Cliente"
        binding.acUserRol.setText(rolName, false)
    }

    /**
     * Recojo los datos del formulario y realizo la inserción o actualización
     * a través de mi ViewModel de gestión de usuarios.
     */
    private fun saveUserChanges() {
        val nombre = binding.etUserNombre.text.toString().trim()
        val apellido = binding.etUserApellido.text.toString().trim()
        val email = binding.etUserEmail.text.toString().trim()
        val genero = binding.acUserGenero.text.toString()
        val pass = binding.etUserPass.text.toString()
        val rolText = binding.acUserRol.text.toString()
        val idEstablecimiento = binding.etUserIdEstablecimiento.text.toString().toIntOrNull()

        if (nombre.isEmpty() || apellido.isEmpty() || email.isEmpty() || idEstablecimiento == null) {
            Toast.makeText(requireContext(), "Por favor, completa todos los campos.", Toast.LENGTH_SHORT).show()
            return
        }

        if (userId == -1 && pass.isBlank()) {
            Toast.makeText(requireContext(), "La contraseña es obligatoria para nuevos usuarios.", Toast.LENGTH_SHORT).show()
            return
        }

        val idRol = if (rolText == "Admin") 1 else 2

        if (userId == -1) {
            val newUser = Usuario(
                nombre = nombre, apellido = apellido, email = email, pass = pass,
                fechaNacimiento = calendar.time, genero = genero,
                idEstablecimiento = idEstablecimiento, idRol = idRol
            )
            viewModel.insertUser(newUser)
            Toast.makeText(requireContext(), "Usuario creado correctamente", Toast.LENGTH_SHORT).show()
        } else {
            val originalUser = currentUser ?: return
            val newPass = if (pass.isNotBlank()) pass else originalUser.pass
            val updatedUser = originalUser.copy(
                nombre = nombre, apellido = apellido, email = email, pass = newPass,
                fechaNacimiento = calendar.time, genero = genero,
                idEstablecimiento = idEstablecimiento, idRol = idRol
            )
            viewModel.updateUser(updatedUser)
            Toast.makeText(requireContext(), "Usuario actualizado correctamente", Toast.LENGTH_SHORT).show()
        }
        parentFragmentManager.popBackStack()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_USER_ID = "user_id"
        fun newInstance(userId: Int) = EditUserFragment().apply {
            arguments = Bundle().apply { putInt(ARG_USER_ID, userId) }
        }
    }
}