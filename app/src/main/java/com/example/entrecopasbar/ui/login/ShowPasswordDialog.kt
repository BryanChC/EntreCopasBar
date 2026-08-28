package com.example.entrecopasbar.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.example.entrecopasbar.databinding.DialogShowPasswordBinding

class ShowPasswordDialog : DialogFragment() {

    private var _binding: DialogShowPasswordBinding? = null
    private val binding get() = _binding!!

    companion object {
        private const val ARG_PASSWORD = "password"

        fun newInstance(password: String): ShowPasswordDialog {
            val fragment = ShowPasswordDialog()
            val args = Bundle().apply {
                putString(ARG_PASSWORD, password)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogShowPasswordBinding.inflate(inflater, container, false)
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val password = arguments?.getString(ARG_PASSWORD)
        binding.tvRecoveredPassword.text = password

        binding.btnOk.setOnClickListener {
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}