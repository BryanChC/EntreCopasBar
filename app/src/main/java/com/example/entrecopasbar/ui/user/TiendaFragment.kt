package com.example.entrecopasbar.ui.user

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels 
import androidx.lifecycle.lifecycleScope
import com.example.entrecopasbar.adapters.ProductoAdapter
import com.example.entrecopasbar.databinding.FragmentTiendaBinding
import kotlinx.coroutines.launch

/**
 * Esta es la pantalla principal de mi tienda.
 * Muestro el catálogo de productos, permito buscarlos por nombre
 * y añadirlos al carrito o marcarlos como favoritos.
 */
class TiendaFragment : Fragment() {

    private var _binding: FragmentTiendaBinding? = null
    private val binding get() = _binding!!

    private val tiendaViewModel: TiendaViewModel by activityViewModels()
    private val userViewModel: UserViewModel by activityViewModels()
    private lateinit var productoAdapter: ProductoAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTiendaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearch()
        observeViewModels()
    }

    private fun setupRecyclerView() {
        productoAdapter = ProductoAdapter(
            onAddToCartClick = { producto ->
                // Intento añadir el producto al carrito verificando el stock en el backend
                tiendaViewModel.agregarAlCarrito(producto) { disponible ->
                    if (disponible) {
                        Toast.makeText(requireContext(), "${producto.nombre} añadido al carrito", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "No hay más unidades disponibles de ${producto.nombre}", Toast.LENGTH_LONG).show()
                    }
                }
            },
            onFavoriteClick = { producto ->
                tiendaViewModel.toggleFavorito(producto.id)
            }
        )
        binding.rvProductos.adapter = productoAdapter
    }

    private fun setupSearch() {
        // Cada vez que el usuario escribe algo, filtro la lista de productos
        binding.etSearch.addTextChangedListener { texto ->
            tiendaViewModel.buscarProductos(texto.toString())
        }
    }

    private fun observeViewModels() { 
        userViewModel.usuarioActual.observe(viewLifecycleOwner) { usuario ->
            usuario?.let {
                tiendaViewModel.setUserId(it.id)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            // Recibo la lista actualizada de productos para mostrarla en pantalla
            tiendaViewModel.productosVisibles.collect { listaProductosConFavorito ->
                productoAdapter.submitList(listaProductosConFavorito)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}