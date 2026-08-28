package com.example.entrecopasbar.ui.user

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.entrecopasbar.R
import com.example.entrecopasbar.adapters.CarritoAdapter
import com.example.entrecopasbar.databinding.FragmentCarritoBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

/**
 * En esta pantalla gestiono el carrito de compras del usuario.
 * Permito ver los productos seleccionados, ajustar cantidades, eliminarlos
 * y finalmente realizar el pago simulado.
 */
class CarritoFragment : Fragment() {

    private var _binding: FragmentCarritoBinding? = null
    private val binding get() = _binding!!

    private val carritoViewModel: CarritoViewModel by activityViewModels()
    private val userViewModel: UserViewModel by activityViewModels()
    private lateinit var carritoAdapter: CarritoAdapter
    private var selectedExpiryDate: String = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCarritoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeViewModels()
        binding.btnCheckout.setOnClickListener {
            showPaymentDialog()
        }
    }

    /**
     * Muestro un diálogo para que el usuario ingrese sus datos de pago.
     * Aquí hago validaciones visuales, como cambiar el icono según el número de tarjeta.
     */
    private fun showPaymentDialog() {
        val dialogBinding = com.example.entrecopasbar.databinding.DialogCardPaymentBinding.inflate(layoutInflater)
        val dialog = androidx.appcompat.app.AlertDialog.Builder(requireContext(), R.style.Theme_EntreCopasBar_Dialog)
            .setView(dialogBinding.root)
            .create()

        dialogBinding.etCardNumber.addTextChangedListener(object : android.text.TextWatcher {
            private var isFormatting = false
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (isFormatting) return
                isFormatting = true

                val number = s.toString().replace(" ", "")
                val formatted = StringBuilder()
                for (i in number.indices) {
                    if (i > 0 && i % 4 == 0) formatted.append(" ")
                    formatted.append(number[i])
                }

                when {
                    number.startsWith("4") -> dialogBinding.tilCardNumber.setStartIconDrawable(R.drawable.ic_search)
                    number.startsWith("5") -> dialogBinding.tilCardNumber.setStartIconDrawable(R.drawable.ic_profile)
                    else -> dialogBinding.tilCardNumber.setStartIconDrawable(R.drawable.ic_cart)
                }

                dialogBinding.tilCardNumber.setStartIconTintList(
                    android.content.res.ColorStateList.valueOf(resources.getColor(R.color.primary_whisky, null))
                )
                dialogBinding.etCardNumber.setText(formatted.toString())
                dialogBinding.etCardNumber.setSelection(formatted.length)
                isFormatting = false
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        dialogBinding.etExpiryDate.setOnClickListener {
            val calendar = java.util.Calendar.getInstance()
            val year = calendar.get(java.util.Calendar.YEAR)
            val month = calendar.get(java.util.Calendar.MONTH)

            android.app.DatePickerDialog(requireContext(), R.style.Theme_EntreCopasBar_DatePicker,
                { _, selectedYear, selectedMonth, _ ->
                    selectedExpiryDate = String.format(java.util.Locale.US, "%02d/%d", selectedMonth + 1, selectedYear)
                    dialogBinding.etExpiryDate.setText(String.format(java.util.Locale.US, "%02d/%02d", selectedMonth + 1, selectedYear % 100))
                }, year, month, 1).show()
        }

        dialogBinding.btnPayNow.setOnClickListener {
            if (isPaymentFormValid(dialogBinding)) {
                dialog.dismiss()
                showLoadingPaymentDialog()
            }
        }

        dialog.show()
        dialog.window?.setLayout(
            android.view.WindowManager.LayoutParams.MATCH_PARENT,
            android.view.WindowManager.LayoutParams.WRAP_CONTENT
        )
    }

    /**
     * Verifico que todos los campos del formulario de pago estén completos y sean válidos.
     */
    private fun isPaymentFormValid(binding: com.example.entrecopasbar.databinding.DialogCardPaymentBinding): Boolean {
        var isValid = true
        if (binding.etCardNumber.text.isNullOrBlank() || binding.etCardNumber.text!!.length < 19) {
            binding.tilCardNumber.error = "Número incompleto"
            isValid = false
        }
        if (binding.etExpiryDate.text.isNullOrBlank()) {
            binding.tilExpiryDate.error = "Seleccione fecha"
            isValid = false
        }
        if (binding.etCVV.text.isNullOrBlank() || binding.etCVV.text!!.length < 3) {
            binding.tilCVV.error = "CVV inválido"
            isValid = false
        }
        if (binding.etCardHolder.text.isNullOrBlank()) {
            binding.tilCardHolder.error = "Ingrese titular"
            isValid = false
        }
        return isValid
    }

    /**
     * Simulo el procesamiento del pago con un diálogo de carga.
     * Una vez finalizado el tiempo, le pido al ViewModel que procese la compra en el backend.
     */
    private fun showLoadingPaymentDialog() {
        val dialogBinding = com.example.entrecopasbar.databinding.DialogLoadingPaymentBinding.inflate(layoutInflater)
        val dialog = androidx.appcompat.app.AlertDialog.Builder(requireContext(), R.style.Theme_EntreCopasBar_Dialog)
            .setView(dialogBinding.root)
            .setCancelable(false)
            .create()
        dialog.window?.setBackgroundDrawable(android.graphics.Color.TRANSPARENT.toDrawable())
        dialog.show()

        viewLifecycleOwner.lifecycleScope.launch {
            delay(3.seconds)
            dialog.dismiss()
            carritoViewModel.procesarPago(selectedExpiryDate)
        }
    }

    /**
     * Navego a la pantalla del voucher entregando todos los detalles de la compra realizada.
     */
    private fun navigateToVoucher() {
        val itemsParaVoucher = carritoViewModel.cartItems.value
        val total = carritoViewModel.totalCarrito.value
        if (itemsParaVoucher.isNotEmpty() && findNavController().currentDestination?.id == R.id.carritoFragment) {
            val action = CarritoFragmentDirections.actionCarritoFragmentToVoucherFragment(
                items = itemsParaVoucher.toTypedArray(),
                total = total.toFloat(),
                expiryDate = selectedExpiryDate
            )
            findNavController().navigate(action)
        }
    }

    private fun setupRecyclerView() {
        carritoAdapter = CarritoAdapter(
            onIncrease = { item ->
                carritoViewModel.incrementarCantidad(item.cartItem, item.producto.stock) { permitido ->
                    if (!permitido) {
                        Toast.makeText(requireContext(), "Stock máximo alcanzado para ${item.producto.nombre}", Toast.LENGTH_LONG).show()
                    }
                }
            },
            onDecrease = { carritoViewModel.disminuirCantidad(it) },
            onRemove = { carritoViewModel.eliminarItem(it) }
        )
        binding.rvCartItems.adapter = carritoAdapter
    }

    private fun observeViewModels() {
        userViewModel.usuarioActual.observe(viewLifecycleOwner) { usuario ->
            usuario?.let { carritoViewModel.setUserId(it.id) }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            carritoViewModel.cartItems.collect { cartItems ->
                carritoAdapter.submitList(cartItems)
                val isEmpty = cartItems.isEmpty()
                binding.tvEmptyCart.isVisible = isEmpty
                binding.rvCartItems.isVisible = !isEmpty
                binding.tvCartTotal.isVisible = !isEmpty
                binding.btnCheckout.isEnabled = !isEmpty
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            carritoViewModel.totalCarrito.collect { total ->
                binding.tvCartTotal.text = getString(R.string.cart_total, total)
            }
        }

        // Aquí manejo el resultado real de la compra desde el backend (validación de stock)
        viewLifecycleOwner.lifecycleScope.launch {
            carritoViewModel.resultadoPago.collect { resultado ->
                when(resultado) {
                    true -> navigateToVoucher()
                    false -> {
                        Toast.makeText(requireContext(), "No se pudo completar la compra. Stock insuficiente.", Toast.LENGTH_LONG).show()
                    }
                    null -> {}
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}