package com.example.entrecopasbar.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.entrecopasbar.R
import com.example.entrecopasbar.data.local.db.AppDatabase
import com.example.entrecopasbar.data.local.entities.Producto
import com.example.entrecopasbar.databinding.FragmentEditProductBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Pantalla para añadir nuevos productos al catálogo o modificar los ya existentes.
 * Aquí el administrador puede actualizar el stock, precio, imágenes y descripciones.
 */
class EditProductFragment : Fragment() {

    private var _binding: FragmentEditProductBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProductManagementViewModel by viewModels {
        ProductManagementViewModelFactory(AppDatabase.getDatabase(requireContext()).productoDao())
    }
    private var productId: Int = -1
    private var currentProduct: Producto? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let { productId = it.getInt(ARG_PRODUCT_ID) }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentEditProductBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (productId == -1) {
            binding.tvTitleProduct.text = "Añadir Nuevo Producto"
        } else {
            binding.tvTitleProduct.text = "Editar Producto"
            loadProductData()
        }

        binding.btnSaveProduct.setOnClickListener { saveProductChanges() }
        binding.btnCancelProduct.setOnClickListener { parentFragmentManager.popBackStack() }
    }

    private fun loadProductData() {
        if (productId == -1) return
        lifecycleScope.launch(Dispatchers.IO) {
            currentProduct = AppDatabase.getDatabase(requireContext()).productoDao().getById(productId)
            withContext(Dispatchers.Main) {
                currentProduct?.let { populateForm(it) }
            }
        }
    }

    private fun populateForm(producto: Producto) {
        binding.etProductNombre.setText(producto.nombre)
        binding.etProductDesc.setText(producto.descProducto)
        binding.etProductMarca.setText(producto.marca)
        binding.etProductPrecio.setText(producto.precio.toString())
        binding.etProductStock.setText(producto.stock.toString())
        binding.etProductImagen.setText(producto.imagen)
        binding.etProductIdEstablecimiento.setText(producto.idEstablecimiento.toString())

        Glide.with(this)
            .load(producto.imagen)
            .placeholder(R.drawable.ic_placeholder)
            .error(R.drawable.ic_error)
            .into(binding.ivProductPreview)
    }

    /**
     * Recojo los datos del producto y mando a guardar los cambios en el catálogo.
     */
    private fun saveProductChanges() {
        val nombre = binding.etProductNombre.text.toString().trim()
        val descProducto = binding.etProductDesc.text.toString().trim()
        val marca = binding.etProductMarca.text.toString().trim()
        val precio = binding.etProductPrecio.text.toString().toDoubleOrNull()
        val stock = binding.etProductStock.text.toString().toIntOrNull()
        val imagen = binding.etProductImagen.text.toString().trim()
        val idEstablecimiento = binding.etProductIdEstablecimiento.text.toString().toIntOrNull()

        if (nombre.isEmpty() || descProducto.isEmpty() || marca.isEmpty() || precio == null || stock == null || imagen.isEmpty() || idEstablecimiento == null) {
            Toast.makeText(requireContext(), "Por favor, completa todos los campos.", Toast.LENGTH_SHORT).show()
            return
        }

        if (productId == -1) {
            val newProduct = Producto(
                nombre = nombre, descProducto = descProducto, marca = marca,
                precio = precio, stock = stock, imagen = imagen, idEstablecimiento = idEstablecimiento
            )
            viewModel.insertProduct(newProduct)
            Toast.makeText(requireContext(), "Producto creado correctamente", Toast.LENGTH_SHORT).show()
        } else {
            val originalProduct = currentProduct ?: return
            val updatedProduct = originalProduct.copy(
                nombre = nombre, descProducto = descProducto, marca = marca,
                precio = precio, stock = stock, imagen = imagen, idEstablecimiento = idEstablecimiento
            )
            viewModel.updateProduct(updatedProduct)
            Toast.makeText(requireContext(), "Producto actualizado correctamente", Toast.LENGTH_SHORT).show()
        }
        parentFragmentManager.popBackStack()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_PRODUCT_ID = "product_id"
        fun newInstance(productId: Int) = EditProductFragment().apply {
            arguments = Bundle().apply { putInt(ARG_PRODUCT_ID, productId) }
        }
    }
}