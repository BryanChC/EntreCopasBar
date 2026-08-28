package com.example.entrecopasbar.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.entrecopasbar.data.local.dao.UsuarioDao
import com.example.entrecopasbar.data.local.entities.Usuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val user: Usuario) : LoginState()
    data class Error(val message: String) : LoginState()
}

sealed class FindUserUiState {
    object Idle : FindUserUiState()
    object Loading : FindUserUiState()
    data class Success(val user: Usuario) : FindUserUiState()
    data class Error(val message: String) : FindUserUiState()
}


class LoginViewModel(private val usuarioDao: UsuarioDao) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState = _loginState.asStateFlow()

    fun handleLogin(email: String, pass: String) {
        _loginState.value = LoginState.Loading
        viewModelScope.launch(Dispatchers.IO) {
            val user = usuarioDao.findByEmail(email)
            withContext(Dispatchers.Main) {
                when {
                    user == null -> _loginState.value = LoginState.Error("Email no registrado")
                    user.pass != pass -> _loginState.value = LoginState.Error("Contraseña incorrecta")
                    else -> _loginState.value = LoginState.Success(user)
                }
            }
        }
    }


    private val _findUserState = MutableStateFlow<FindUserUiState>(FindUserUiState.Idle)
    val findUserState = _findUserState.asStateFlow()

    fun findUserByEmail(email: String) {
        _findUserState.value = FindUserUiState.Loading
        viewModelScope.launch(Dispatchers.IO) {
            val user = usuarioDao.findByEmail(email)
            val newState = if (user != null) {
                FindUserUiState.Success(user)
            } else {
                FindUserUiState.Error("No se encontró una cuenta con ese email")
            }
            _findUserState.value = newState
        }
    }

    fun resetFindUserState() {
        _findUserState.value = FindUserUiState.Idle
    }

}

class LoginViewModelFactory(private val usuarioDao: UsuarioDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginViewModel(usuarioDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}