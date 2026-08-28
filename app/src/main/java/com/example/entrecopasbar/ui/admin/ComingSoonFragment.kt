package com.example.entrecopasbar.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.entrecopasbar.R

/**
 * Fragmento genérico que uso para indicar que una funcionalidad todavía está en desarrollo.
 */
class ComingSoonFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_coming_soon, container, false)
        val title = arguments?.getString(ARG_TITLE) ?: "Próximamente"
        view.findViewById<TextView>(R.id.tv_coming_soon_title).text = title
        return view
    }

    companion object {
        private const val ARG_TITLE = "title"
        fun newInstance(title: String): ComingSoonFragment {
            return ComingSoonFragment().apply {
                arguments = Bundle().apply { putString(ARG_TITLE, title) }
            }
        }
    }
}