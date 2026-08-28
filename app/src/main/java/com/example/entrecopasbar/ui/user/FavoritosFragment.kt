package com.example.entrecopasbar.ui.user

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.entrecopasbar.adapters.ProductoAdapter
import com.example.entrecopasbar.data.local.entities.Producto
import com.example.entrecopasbar.databinding.FragmentFavoritosBinding
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Esta pantalla muestra únicamente los productos que el usuario ha marcado como favoritos.
 * Reutilizo la misma lógica de la tienda pero filtrando solo los elementos destacados.
 */
class FavoritosFragment : Fragment() {

    private var _binding: FragmentFavoritosBinding? = null
    private val binding get() = _binding!!
    private val tiendaViewModel: TiendaViewModel by activityViewModels()
    private val userViewModel: UserViewModel by activityViewModels()
    private lateinit var productoAdapter: ProductoAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFavoritosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeViewModels()
    }

    private fun setupRecyclerView() {
        productoAdapter = ProductoAdapter(
            onAddToCartClick = { producto ->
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
        binding.rvFavoritos.adapter = productoAdapter
    }

    private fun observeViewModels() {
        userViewModel.usuarioActual.observe(viewLifecycleOwner) { usuario ->
            usuario?.let { tiendaViewModel.setUserId(it.id) }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            // Filtro los productos para mostrar solo los que tienen el flag de favorito en true
            tiendaViewModel.productosVisibles
                .map { listaDePares -> listaDePares.filter { par -> par.second } }
                .collect { listaFiltradaDePares ->
                    productoAdapter.submitList(listaFiltradaDePares)
                    binding.tvEmptyFavorites.isVisible = listaFiltradaDePares.isEmpty()
                    binding.rvFavoritos.isVisible = listaFiltradaDePares.isNotEmpty()
                }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}