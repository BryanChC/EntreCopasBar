package com.example.entrecopasbar.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.example.entrecopasbar.R
import com.example.entrecopasbar.databinding.ActivityMainBinding
import com.example.entrecopasbar.ui.login.LoginActivity
import com.example.entrecopasbar.ui.user.UserViewModel

/**
 * Soy la actividad principal de la aplicación.
 * Me encargo de gestionar la navegación principal a través de fragments,
 * mostrar el mensaje de bienvenida al usuario y manejar la barra de herramientas.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val userViewModel: UserViewModel by viewModels()
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Inflando mi diseño principal
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        // Configuro la navegación de la app
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.main_fragment_container) as NavHostFragment
        navController = navHostFragment.navController

        binding.bottomNavigation.setupWithNavController(navController)

        // Defino las pantallas principales para la barra superior
        val appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.navigation_tienda,
                R.id.navigation_favoritos,
                R.id.navigation_perfil
            )
        )
        setupActionBarWithNavController(navController, appBarConfiguration)

        val userId = intent.getIntExtra("USER_ID", -1)
        if (userId != -1) {
            userViewModel.cargarUsuario(userId)
        } else {
            goToLogin()
            return
        }

        setupObservers()

        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.tvWelcomeUser.isVisible = destination.id == R.id.navigation_tienda
            
            val title = when (destination.id) {
                R.id.navigation_tienda -> getString(R.string.title_tienda)
                R.id.navigation_favoritos -> getString(R.string.title_favoritos)
                R.id.navigation_perfil -> getString(R.string.title_perfil)
                R.id.carritoFragment -> "Mi Carrito"
                R.id.voucherFragment -> "Recibo"
                else -> ""
            }
            findViewById<android.widget.TextView>(R.id.tvToolbarTitle)?.text = title
        }
    }

    private fun setupObservers() {
        // Observo los datos del usuario para mostrar un mensaje personalizado
        userViewModel.usuarioActual.observe(this) { usuario ->
            usuario?.let {
                val name = it.nombre.split(" ")[0] // Solo el primer nombre
                val welcomeMessage = if (it.genero.equals("Masculino", ignoreCase = true)) {
                    getString(R.string.welcome_masculino, name)
                } else {
                    getString(R.string.welcome_femenino, name)
                }
                binding.tvWelcomeUser.text = welcomeMessage
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_toolbar_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_cart -> {
                // Navego al carrito desde el menú superior
                navController.navigate(R.id.carritoFragment)
                true
            }
            R.id.action_logout -> {
                // Cierro sesión y regreso al login
                goToLogin()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }

    private fun goToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
