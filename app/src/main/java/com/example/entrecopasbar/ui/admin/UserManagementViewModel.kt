package com.example.entrecopasbar.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.entrecopasbar.data.local.entities.Usuario
import com.example.entrecopasbar.data.local.dao.UsuarioDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de la lógica para administrar usuarios.
 */
class UserManagementViewModel(private val usuarioDao: UsuarioDao) : ViewModel() {

    // Lista de todos los usuarios registrados que se actualiza en tiempo real
    val allUsers: StateFlow<List<Usuario>> = usuarioDao.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun deleteUser(usuario: Usuario) {
        viewModelScope.launch { usuarioDao.delete(usuario) }
    }

    fun insertUser(usuario: Usuario) {
        viewModelScope.launch { usuarioDao.insert(usuario) }
    }

    fun updateUser(usuario: Usuario) {
        viewModelScope.launch { usuarioDao.update(usuario) }
    }
}

class UserManagementViewModelFactory(private val usuarioDao: UsuarioDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserManagementViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UserManagementViewModel(usuarioDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}