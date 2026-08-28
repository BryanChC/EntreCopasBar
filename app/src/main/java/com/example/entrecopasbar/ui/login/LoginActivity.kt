package com.example.entrecopasbar.ui.login

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.content.Intent
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import com.example.entrecopasbar.R
import com.example.entrecopasbar.data.local.db.AppDatabase
import com.example.entrecopasbar.data.local.entities.Usuario
import com.example.entrecopasbar.databinding.ActivityLoginBinding
import com.example.entrecopasbar.ui.admin.AdminActivity
import com.example.entrecopasbar.ui.main.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Esta es la pantalla de inicio de mi app. Aquí controlo el acceso de los usuarios,
 * muestro un video de fondo bien elegante y manejo las animaciones de entrada.
 */
class LoginActivity : AppCompatActivity(), TextureView.SurfaceTextureListener {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var loginViews: List<View>
    private var mediaPlayer: MediaPlayer? = null

    // Inicializo mi ViewModel usando la base de datos local que he configurado
    private val loginViewModel: LoginViewModel by viewModels {
        LoginViewModelFactory(AppDatabase.getDatabase(applicationContext).usuarioDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Uso DataBinding para que el código sea más limpio y no estar usando findViewByID
        binding = DataBindingUtil.setContentView(this, R.layout.activity_login)
        binding.videoViewAuth.surfaceTextureListener = this

        lifecycleScope.launch(Dispatchers.IO) {
            // Me aseguro de que la base de datos esté lista al iniciar. Si es la primera vez, se poblará sola.
            AppDatabase.getDatabase(applicationContext).usuarioDao().countUsers()
            withContext(Dispatchers.Main) {
                initializeUiLogic()
            }
        }
    }

    private fun initializeUiLogic() {
        // Agrupo mis vistas para poder aplicarles la animación de entrada a todas juntas
        loginViews = listOf(
            binding.ivLogo,
            binding.tvTitleStore,
            binding.tilEmail,
            binding.tilPassword,
            binding.btnLogin,
            binding.btnRegister,
            binding.tvForgotPassword
        )

        supportFragmentManager.addOnBackStackChangedListener {
            if (supportFragmentManager.backStackEntryCount == 0) {
                showLoginView(withAnimation = true)
            }
        }

        setupListeners()
        observeViewModel()
        showLoginView(withAnimation = true)
    }

    override fun onPause() {
        super.onPause()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    override fun onResume() {
        super.onResume()
        if (binding.videoViewAuth.isAvailable) {
            startVideoPlayback(binding.videoViewAuth.surfaceTexture!!)
        }
    }

    override fun onSurfaceTextureAvailable(surfaceTexture: SurfaceTexture, width: Int, height: Int) {
        startVideoPlayback(surfaceTexture)
    }

    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
        mediaPlayer?.release()
        mediaPlayer = null
        return true
    }

    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {}
    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {}

    /**
     * Aquí configuro el video que se reproduce de fondo. Le quito el sonido
     * y lo pongo en bucle para que se vea siempre activo.
     */
    private fun startVideoPlayback(surfaceTexture: SurfaceTexture) {
        mediaPlayer?.release()
        val surface = Surface(surfaceTexture)
        try {
            val videoPath = "android.resource://$packageName/${R.raw.login_video}"
            mediaPlayer = MediaPlayer().apply {
                setDataSource(this@LoginActivity, Uri.parse(videoPath))
                setSurface(surface)
                isLooping = true
                setVolume(0f, 0f)
                setOnPreparedListener { mp ->
                    adjustAspectRatio(mp.videoWidth, mp.videoHeight)
                    mp.start()
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error al cargar el video de fondo", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Con esto ajusto el video para que ocupe toda la pantalla sin verse estirado,
     * manteniendo la relación de aspecto correcta.
     */
    private fun adjustAspectRatio(videoWidth: Int, videoHeight: Int) {
        val viewWidth = binding.videoViewAuth.width.toFloat()
        val viewHeight = binding.videoViewAuth.height.toFloat()
        val videoRatio = videoWidth.toFloat() / videoHeight.toFloat()
        val viewRatio = viewWidth / viewHeight

        val matrix = Matrix()
        var scaleX = 1.0f
        var scaleY = 1.0f

        if (videoRatio > viewRatio) {
            scaleY = videoRatio / viewRatio
        } else {
            scaleX = viewRatio / videoRatio
        }

        matrix.setScale(scaleX, scaleY, viewWidth / 2, viewHeight / 2)
        binding.videoViewAuth.setTransform(matrix)
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            if (isFormValid()) {
                val email = binding.etEmailLogin.text.toString().trim()
                val password = binding.etPasswordLogin.text.toString()
                loginViewModel.handleLogin(email, password)
            }
        }
        binding.btnRegister.setOnClickListener { showRegistrationFragment() }
        binding.tvForgotPassword.setOnClickListener {
            ForgotPasswordDialog().show(supportFragmentManager, "ForgotPasswordDialog")
        }
    }

    private fun showRegistrationFragment() {
        loginViews.forEach { it.visibility = View.GONE }
        binding.fragmentContainer.visibility = View.VISIBLE
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                android.R.anim.fade_in, android.R.anim.fade_out,
                android.R.anim.fade_in, android.R.anim.fade_out
            )
            .replace(binding.fragmentContainer.id, AgregarUsuarioFragment())
            .addToBackStack(null)
            .commit()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            // Me quedo escuchando los cambios en el estado del login para avisarle al usuario
            loginViewModel.loginState.collectLatest { state ->
                binding.tilPassword.error = null
                when (state) {
                    is LoginState.Loading -> {
                        binding.btnLogin.isEnabled = false
                        binding.btnLogin.text = "Ingresando..."
                    }
                    is LoginState.Success -> handleSuccessfulLogin(state.user)
                    is LoginState.Error -> {
                        binding.btnLogin.isEnabled = true
                        binding.btnLogin.text = "Login"
                        binding.tilPassword.error = state.message
                        Toast.makeText(this@LoginActivity, state.message, Toast.LENGTH_SHORT).show()
                    }
                    is LoginState.Idle -> {
                        binding.btnLogin.isEnabled = true
                        binding.btnLogin.text = "Login"
                    }
                }
            }
        }
    }

    /**
     * Si los datos son correctos, mando al usuario a la pantalla principal o al panel
     * de administración si es que tiene permisos.
     */
    private fun handleSuccessfulLogin(user: Usuario) {
        Toast.makeText(this, "¡Bienvenido, ${user.nombre}!", Toast.LENGTH_SHORT).show()
        val targetActivity = if (user.idRol == 1) AdminActivity::class.java else MainActivity::class.java
        val intent = Intent(this, targetActivity).apply { putExtra("USER_ID", user.id) }
        startActivity(intent)
        finish()
    }

    /**
     * Valido que no me dejen campos vacíos y que el email tenga el formato que corresponde.
     */
    private fun isFormValid(): Boolean {
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        var isValid = true

        if (binding.etEmailLogin.text.isNullOrBlank()) {
            binding.tilEmail.error = "El email no puede estar vacío"
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(binding.etEmailLogin.text.toString()).matches()) {
            binding.tilEmail.error = "Formato de email inválido"
            isValid = false
        }

        if (binding.etPasswordLogin.text.isNullOrBlank()) {
            binding.tilPassword.error = "La contraseña no puede estar vacía"
            isValid = false
        }
        return isValid
    }

    private fun showLoginView(withAnimation: Boolean) {
        binding.fragmentContainer.visibility = View.GONE
        loginViews.forEach { it.visibility = View.VISIBLE }
        if (withAnimation) {
            playEntryAnimation()
        }
    }

    /**
     * Esta es la animación que hace que los elementos aparezcan desde abajo con un efecto suave.
     */
    private fun playEntryAnimation() {
        val animators = loginViews.mapIndexed { index, view ->
            view.alpha = 0f
            view.translationY = 150f
            val alpha = PropertyValuesHolder.ofFloat(View.ALPHA, 1f)
            val translationY = PropertyValuesHolder.ofFloat(View.TRANSLATION_Y, 0f)
            ObjectAnimator.ofPropertyValuesHolder(view, alpha, translationY).apply {
                duration = 800
                startDelay = 100L * index
                interpolator = android.view.animation.OvershootInterpolator(1.2f)
            }
        }
        AnimatorSet().apply {
            playTogether(animators)
            startDelay = 300
            start()
        }
    }
}