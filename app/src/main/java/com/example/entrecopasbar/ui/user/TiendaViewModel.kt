package com.example.entrecopasbar.ui.user

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.entrecopasbar.data.local.db.AppDatabase
import com.example.entrecopasbar.data.local.entities.Producto
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * Este ViewModel se encarga de la lógica de la tienda.
 * Manejo la lista de productos, el filtrado por búsqueda, el sistema de favoritos
 * y la comunicación con el DAO del carrito para añadir productos.
 */
class TiendaViewModel(application: Application) : AndroidViewModel(application) {
    private val productoDao = AppDatabase.getDatabase(application).productoDao()
    private val cartItemDao = AppDatabase.getDatabase(application).cartItemDao()

    private val _userId = MutableStateFlow<Int?>(null)
    private val _originalProductos = MutableStateFlow<List<Producto>>(emptyList())
    private val _busquedaQuery = MutableStateFlow("")
    private val _favoritosIds = MutableStateFlow<Set<Int>>(emptySet())

    // Combino la lista de productos con la búsqueda y los favoritos para emitir el estado final de la UI
    val productosVisibles: StateFlow<List<Pair<Producto, Boolean>>> =
        combine(_originalProductos, _busquedaQuery, _favoritosIds) { productos, query, favIds ->
            val productosFiltrados = if (query.isBlank()) {
                productos
            } else {
                productos.filter { it.nombre.contains(query, ignoreCase = true) }
            }
            productosFiltrados.map { producto ->
                Pair(producto, favIds.contains(producto.id))
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // Al iniciar, me quedo escuchando cualquier cambio en el catálogo de productos de mi DB
        viewModelScope.launch {
            productoDao.getAll().collect { listaProductos ->
                _originalProductos.value = listaProductos
            }
        }
    }

    fun setUserId(userId: Int) {
        _userId.value = userId
    }

    fun buscarProductos(query: String) {
        _busquedaQuery.value = query
    }

    /**
     * Intento agregar un producto al carrito. El DAO se encarga de verificar
     * si todavía queda stock antes de permitir la inserción o el incremento.
     */
    fun agregarAlCarrito(producto: Producto, onResultado: (Boolean) -> Unit) = viewModelScope.launch {
        _userId.value?.let { currentUserId ->
            val resultado = cartItemDao.upsert(currentUserId, producto.id, producto.stock)
            onResultado(resultado)
        }
    }

    /**
     * Manejo mi propia lista de favoritos en memoria para esta sesión.
     */
    fun toggleFavorito(productoId: Int) {
        val actualesFavoritos = _favoritosIds.value.toMutableSet()
        if (actualesFavoritos.contains(productoId)) {
            actualesFavoritos.remove(productoId)
        } else {
            actualesFavoritos.add(productoId)
        }
        _favoritosIds.value = actualesFavoritos
    }
}