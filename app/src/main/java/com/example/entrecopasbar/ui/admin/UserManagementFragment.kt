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
import com.example.entrecopasbar.data.local.entities.Usuario
import com.example.entrecopasbar.databinding.FragmentUserManagementBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Pantalla para la administración de usuarios del sistema.
 * Permite listar, editar y dar de baja a los usuarios registrados.
 */
class UserManagementFragment : Fragment() {

    private var _binding: FragmentUserManagementBinding? = null
    private val binding get() = _binding!!
    private val viewModel: UserManagementViewModel by viewModels {
        UserManagementViewModelFactory(AppDatabase.getDatabase(requireContext()).usuarioDao())
    }
    private lateinit var userAdapter: UserAdminAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentUserManagementBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeUsers()
        binding.fabAddUser.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.admin_fragment_container, EditUserFragment.newInstance(-1)) 
                .addToBackStack(null)
                .commit()
        }
    }

    private fun setupRecyclerView() {
        userAdapter = UserAdminAdapter(
            onEditClick = { usuario ->
                parentFragmentManager.beginTransaction()
                    .replace(R.id.admin_fragment_container, EditUserFragment.newInstance(usuario.id))
                    .addToBackStack(null)
                    .commit()
            },
            onDeleteClick = { usuario -> showDeleteConfirmationDialog(usuario) }
        )
        binding.recyclerViewUsers.adapter = userAdapter
    }

    private fun observeUsers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.allUsers.collectLatest { users ->
                userAdapter.submitList(users)
                binding.progressBar.isVisible = false
            }
        }
    }

    private fun showDeleteConfirmationDialog(usuario: Usuario) {
        AlertDialog.Builder(requireContext())
            .setTitle("Confirmar Eliminación")
            .setMessage("¿Estás seguro de que deseas eliminar a ${usuario.nombre}?")
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.deleteUser(usuario)
                Toast.makeText(requireContext(), "${usuario.nombre} eliminado.", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}