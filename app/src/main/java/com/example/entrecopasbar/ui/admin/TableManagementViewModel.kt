package com.example.entrecopasbar.ui.admin

import android.app.Application
import androidx.lifecycle.*
import com.example.entrecopasbar.data.local.db.AppDatabase
import com.example.entrecopasbar.data.local.entities.Mesa
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * En este ViewModel gestiono toda la lógica de las mesas del bar desde el lado del administrador.
 * Me encargo de listar todas las mesas, agregar nuevas, actualizarlas o eliminarlas.
 */
class TableManagementViewModel(application: Application) : AndroidViewModel(application) {

    private val mesaDao = AppDatabase.getDatabase(application).mesaDao()

    // Mantengo una lista actualizada de todas las mesas registradas en la DB
    val allTables: StateFlow<List<Mesa>> = mesaDao.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun insertTable(numeroMesa: Int, capacidad: Int) {
        viewModelScope.launch {
            val nuevaMesa = Mesa(
                numeroMesa = numeroMesa,
                capacidad = capacidad,
                estado = "Disponible",
                idEstablecimiento = 1 
            )
            mesaDao.insert(nuevaMesa)
        }
    }

    fun updateTable(mesa: Mesa) {
        viewModelScope.launch { mesaDao.update(mesa) }
    }

    fun deleteTable(mesa: Mesa) {
        viewModelScope.launch { mesaDao.delete(mesa) }
    }
}