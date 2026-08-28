package com.example.entrecopasbar.ui.admin

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.entrecopasbar.data.local.db.AppDatabase
import com.example.entrecopasbar.data.local.entities.Establecimiento
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * En este ViewModel gestiono toda la información referente a mis locales (Establecimientos).
 * Me conecto al DAO para realizar las operaciones básicas de consulta, inserción y eliminación.
 */
class EstablecimientoViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).establecimientoDao()

    // Obtengo un flujo de datos que se actualiza automáticamente cuando hay cambios en los locales
    val todosLosEstablecimientos: Flow<List<Establecimiento>> = dao.getAll()

    fun insertar(establecimiento: Establecimiento) = viewModelScope.launch {
        dao.insert(establecimiento)
    }

    fun actualizar(establecimiento: Establecimiento) = viewModelScope.launch {
        dao.update(establecimiento)
    }

    fun borrar(establecimiento: Establecimiento) = viewModelScope.launch {
        dao.delete(establecimiento)
    }
}