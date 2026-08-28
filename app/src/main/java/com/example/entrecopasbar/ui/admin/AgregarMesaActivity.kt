package com.example.entrecopasbar.ui.admin

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.entrecopasbar.R
import com.example.entrecopasbar.data.local.db.AppDatabase
import com.example.entrecopasbar.data.local.entities.Mesa
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Soy la pantalla para agregar o editar una mesa.
 * Manejo la entrada de datos (número y capacidad) y persisto los cambios en la base de datos local.
 */
class AgregarMesaActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private var mesaId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar_mesa)

        db = AppDatabase.getDatabase(this)

        val etNumeroMesa = findViewById<EditText>(R.id.etNumeroMesa)
        val etCapacidadMesa = findViewById<EditText>(R.id.etCapacidadMesa)
        val btnGuardar = findViewById<Button>(R.id.btnGuardar)
        val btnCancelar = findViewById<Button>(R.id.btnCancelar)

        mesaId = intent.getIntExtra("mesa_id", -1).takeIf { it != -1 }

        if (mesaId != null) {
            btnGuardar.text = "Actualizar Mesa"
            lifecycleScope.launch(Dispatchers.IO) {
                val mesa = db.mesaDao().getById(mesaId!!)
                withContext(Dispatchers.Main) {
                    etNumeroMesa.setText(mesa?.numeroMesa.toString())
                    etCapacidadMesa.setText(mesa?.capacidad.toString())
                }
            }
        } else {
            btnGuardar.text = "Registrar Mesa"
        }

        btnGuardar.setOnClickListener {
            val numeroMesaStr = etNumeroMesa.text.toString()
            val capacidadStr = etCapacidadMesa.text.toString()

            if (numeroMesaStr.isNotEmpty() && capacidadStr.isNotEmpty()) {
                val numeroMesa = numeroMesaStr.toInt()
                val capacidad = capacidadStr.toInt()

                lifecycleScope.launch(Dispatchers.IO) {
                    if (mesaId == null) {
                        val nuevaMesa = Mesa(
                            numeroMesa = numeroMesa,
                            capacidad = capacidad,
                            estado = "Libre",
                            idEstablecimiento = 1
                        )
                        db.mesaDao().insert(nuevaMesa)
                    } else {
                        val mesaActualizada = Mesa(
                            id = mesaId!!,
                            numeroMesa = numeroMesa,
                            capacidad = capacidad,
                            estado = db.mesaDao().getById(mesaId!!)?.estado ?: "Libre",
                            idEstablecimiento = 1
                        )
                        db.mesaDao().update(mesaActualizada)
                    }
                    withContext(Dispatchers.Main) {
                        setResult(RESULT_OK)
                        finish()
                    }
                }
            } else {
                Toast.makeText(this, "Por favor, complete todos los campos", Toast.LENGTH_SHORT).show()
            }
        }

        btnCancelar.setOnClickListener {
            finish()
        }
    }
}
