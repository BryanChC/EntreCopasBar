package com.example.entrecopasbar.ui.user

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.example.entrecopasbar.data.local.db.AppDatabase
import com.example.entrecopasbar.data.local.entities.CartItem
import com.example.entrecopasbar.data.local.entities.DetalleOrden
import com.example.entrecopasbar.data.local.entities.Orden
import com.example.entrecopasbar.data.local.model.CartItemWithProduct
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * En este ViewModel controlo toda la lógica del carrito y el proceso de pago.
 * Calculo el total, gestiono las cantidades y aseguro que el pago sea una transacción segura
 * que descuente el stock correctamente en el backend.
 */
class CarritoViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val cartItemDao = db.cartItemDao()
    private val _userId = MutableStateFlow<Int?>(null)

    private val _resultadoPago = MutableStateFlow<Boolean?>(null)
    val resultadoPago: StateFlow<Boolean?> = _resultadoPago.asStateFlow()

    // Obtengo los productos del carrito del usuario actual en tiempo real
    val cartItems: StateFlow<List<CartItemWithProduct>> =
        _userId
            .filterNotNull()
            .flatMapLatest { id -> cartItemDao.getCartItemsWithProducts(id) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    // Calculo el precio total de la compra sumando cada producto por su cantidad
    val totalCarrito: StateFlow<Double> =
        cartItems
            .map { list -> list.sumOf { it.cartItem.quantity * it.producto.precio } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 0.0
            )

    fun setUserId(userId: Int) {
        _userId.value = userId
    }

    /**
     * Incremento la cantidad de un producto, pero solo si hay stock suficiente en el establecimiento.
     */
    fun incrementarCantidad(cartItem: CartItem, stockDisponible: Int, onResultado: (Boolean) -> Unit) = viewModelScope.launch {
        if (cartItem.quantity < stockDisponible) {
            val updatedItem = cartItem.copy(quantity = cartItem.quantity + 1)
            cartItemDao.update(updatedItem)
            onResultado(true)
        } else {
            onResultado(false)
        }
    }

    /**
     * Disminuyo la cantidad o elimino el producto si ya no queda ninguno.
     */
    fun disminuirCantidad(cartItem: CartItem) = viewModelScope.launch {
        if (cartItem.quantity > 1) {
            val updatedItem = cartItem.copy(quantity = cartItem.quantity - 1)
            cartItemDao.update(updatedItem)
        } else {
            cartItemDao.deleteItem(cartItem.idUsuario, cartItem.idProducto)
        }
    }

    fun eliminarItem(cartItem: CartItem) = viewModelScope.launch {
        cartItemDao.deleteItem(cartItem.idUsuario, cartItem.idProducto)
    }

    /**
     * Proceso el pago final. Uso una transacción de Room para asegurar que
     * se cree la orden, se inserten los detalles y se descuente el stock al mismo tiempo.
     * Si algo falla (ej. alguien compró el último producto mientras yo pagaba), cancelo todo.
     */
    fun procesarPago(fechaVencimiento: String) = viewModelScope.launch {
        _resultadoPago.value = null
        val currentUserId = _userId.value ?: return@launch
        val items = cartItems.value
        val total = totalCarrito.value

        val ordenDao = db.ordenDao()
        val detalleOrdenDao = db.detalleOrdenDao()
        val productoDao = db.productoDao()

        if (items.isEmpty()) {
            _resultadoPago.value = false
            return@launch
        }

        // Una última verificación de stock justo antes de pagar
        for (item in items) {
            val productoActual = productoDao.getById(item.producto.id)
            if (productoActual == null || productoActual.stock < item.cartItem.quantity) {
                _resultadoPago.value = false
                return@launch
            }
        }

        val sdfFecha = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
        val sdfHora = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
        val now = java.util.Date()

        val nuevaOrden = Orden(
            nroOrden = "EC-${System.currentTimeMillis()}",
            fechaOrden = sdfFecha.format(now),
            horaOrden = sdfHora.format(now),
            total = total,
            metodoPago = "Tarjeta",
            fechaVencimientoTarjeta = fechaVencimiento,
            idEstablecimiento = 1,
            idUsuario = currentUserId
        )

        try {
            db.withTransaction {
                val ordenId = ordenDao.insert(nuevaOrden).toInt()
                items.forEach { item ->
                    // Descuento el stock del producto
                    val actualizado = productoDao.reduceStock(item.producto.id, item.cartItem.quantity)
                    if (actualizado == 0) throw Exception("Stock insuficiente")

                    // Registro el detalle de esta orden
                    detalleOrdenDao.insert(DetalleOrden(
                        idOrden = ordenId,
                        idProducto = item.producto.id,
                        cantidad = item.cartItem.quantity
                    ))
                }
                // Limpio el carrito una vez confirmada la compra
                cartItemDao.clearCart(currentUserId)
            }
            _resultadoPago.value = true
        } catch (e: Exception) {
            _resultadoPago.value = false
        }
    }
}