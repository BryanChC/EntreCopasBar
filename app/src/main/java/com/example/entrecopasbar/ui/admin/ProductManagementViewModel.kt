package com.example.entrecopasbar.ui.admin

import androidx.lifecycle.*
import com.example.entrecopasbar.data.local.entities.Producto
import com.example.entrecopasbar.data.local.dao.ProductoDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Gestiono la lógica de negocio para la administración de productos.
 */
class ProductManagementViewModel(private val productoDao: ProductoDao) : ViewModel() {

    // Mantengo un flujo con todos los productos para que la UI se actualice sola
    val allProducts: StateFlow<List<Producto>> = productoDao.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun deleteProduct(producto: Producto) {
        viewModelScope.launch { productoDao.delete(producto) }
    }

    fun insertProduct(producto: Producto) {
        viewModelScope.launch { productoDao.insert(producto) }
    }

    fun updateProduct(producto: Producto) {
        viewModelScope.launch { productoDao.update(producto) }
    }
}

class ProductManagementViewModelFactory(private val productoDao: ProductoDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductManagementViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProductManagementViewModel(productoDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}