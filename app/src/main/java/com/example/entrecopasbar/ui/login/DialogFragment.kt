package com.example.entrecopasbar.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels 
import androidx.lifecycle.lifecycleScope
import com.example.entrecopasbar.data.local.db.AppDatabase
import com.example.entrecopasbar.databinding.DialogForgotPasswordBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ForgotPasswordDialog : DialogFragment() {

    private var _binding: DialogForgotPasswordBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LoginViewModel by activityViewModels {
        LoginViewModelFactory(AppDatabase.getDatabase(requireContext()).usuarioDao())
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogForgotPasswordBinding.inflate(inflater, container, false)
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        observeViewModel() 
    }

    private fun setupListeners() {
        binding.btnClose.setOnClickListener {
            dismiss()
        }

        binding.btnValidateEmail.setOnClickListener {
            val email = binding.etForgotEmail.text.toString().trim()
            if (email.isNotBlank()) {
                binding.tilForgotEmail.error = null
                viewModel.findUserByEmail(email)
            } else {
                binding.tilForgotEmail.error = "Ingresa un email"
            }
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.findUserState.collectLatest { state ->
                binding.btnValidateEmail.isEnabled = state !is FindUserUiState.Loading

                when (state) {
                    is FindUserUiState.Loading -> {
                    }
                    is FindUserUiState.Success -> {
                        dismiss() 
                        ShowPasswordDialog.newInstance(state.user.pass).show(parentFragmentManager, "ShowPasswordDialog")
                        viewModel.resetFindUserState()
                    }
                    is FindUserUiState.Error -> {
                        Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                    }
                    is FindUserUiState.Idle -> {
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        viewModel.resetFindUserState()
        _binding = null
    }
}