package com.example.entrecopasbar.ui.admin

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.entrecopasbar.R
import com.example.entrecopasbar.adapters.MesaAdapter
import com.example.entrecopasbar.data.local.entities.Mesa
import com.example.entrecopasbar.databinding.ActivityListaMesasBinding
import kotlinx.coroutines.launch

/**
 * Soy la pantalla que muestra todas las mesas registradas.
 * Permito ver el listado, navegar a la edición de una mesa o eliminarla mediante una pulsación larga.
 */
class ListaMesasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListaMesasBinding
    private val viewModel: TableManagementViewModel by viewModels()
    private lateinit var mesaAdapter: MesaAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListaMesasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        mesaAdapter = MesaAdapter(
            onTableClicked = { mesa ->
                val intent = Intent(this, AgregarMesaActivity::class.java).apply {
                    putExtra("mesa_id", mesa.id)
                }
                startActivity(intent)
            },
            onTableLongClicked = { mesa ->
                showDeleteConfirmationDialog(mesa)
            }
        )
        binding.recyclerViewMesas.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewMesas.adapter = mesaAdapter

        lifecycleScope.launch {
            viewModel.allTables.collect { mesas ->
                mesaAdapter.submitList(mesas)
            }
        }

        binding.fabAgregarMesa.setOnClickListener {
            val intent = Intent(this, AgregarMesaActivity::class.java)
            startActivity(intent)
        }
    }

    private fun showDeleteConfirmationDialog(mesa: Mesa) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Mesa")
            .setMessage("¿Estás seguro de que deseas eliminar la Mesa N° ${mesa.numeroMesa}?")
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.deleteTable(mesa)
                Toast.makeText(this, "Mesa eliminada", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
