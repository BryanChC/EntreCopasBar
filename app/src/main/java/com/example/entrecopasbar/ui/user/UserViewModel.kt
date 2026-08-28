package com.example.entrecopasbar.ui.user

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.entrecopasbar.data.local.db.AppDatabase
import com.example.entrecopasbar.data.local.entities.Usuario
import kotlinx.coroutines.launch

/**
 * En este ViewModel gestiono la información del usuario que ha iniciado sesión.
 * Me encargo de cargar su perfil y aplicar cualquier actualización que haga en sus datos.
 */
class UserViewModel(application: Application) : AndroidViewModel(application) {
    private val usuarioDao = AppDatabase.getDatabase(application).usuarioDao()

    private val _usuarioActual = MutableLiveData<Usuario?>()
    val usuarioActual: LiveData<Usuario?> get() = _usuarioActual

    /**
     * Cargo los detalles del usuario desde la base de datos local usando su ID.
     */
    fun cargarUsuario(userId: Int) {
        viewModelScope.launch {
            _usuarioActual.value = usuarioDao.getUsuarioById(userId)
        }
    }

    /**
     * Aquí guardo los cambios que el usuario realice en su perfil y recargo los datos.
     */
    fun actualizarUsuario(usuario: Usuario) {
        viewModelScope.launch {
            usuarioDao.update(usuario)
            cargarUsuario(usuario.id)
        }
    }
}