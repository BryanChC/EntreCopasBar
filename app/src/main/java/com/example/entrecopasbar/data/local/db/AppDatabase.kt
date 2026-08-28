package com.example.entrecopasbar.data.local.db

import android.content.Context
import android.util.Log
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.entrecopasbar.data.local.dao.*
import com.example.entrecopasbar.data.local.entities.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Esta es la clase principal donde configuro mi base de datos SQLite con Room.
 * Aquí defino qué tablas voy a usar, la versión de la base y cómo se debe comportar
 * cuando la app se abre por primera vez.
 */
@Database(
    entities = [
        Usuario::class, Establecimiento::class, Mesa::class,
        Orden::class, Producto::class, DetalleOrden::class,
        CartItem::class, Rol::class
    ],
    version = 14, 
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    // Defino los métodos para acceder a mis DAOs. Room se encarga de implementarlos.
    abstract fun usuarioDao(): UsuarioDao
    abstract fun establecimientoDao(): EstablecimientoDao
    abstract fun mesaDao(): MesaDao
    abstract fun ordenDao(): OrdenDao
    abstract fun productoDao(): ProductoDao
    abstract fun detalleOrdenDao(): DetalleOrdenDao
    abstract fun cartItemDao(): CartItemDao
    abstract fun rolDao(): RolDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Uso un patrón Singleton para asegurarme de que solo exista una instancia
         * de mi base de datos en toda la aplicación, ahorrando recursos.
         */
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "entrecopas_db"
                )
                    // Si hago cambios en la estructura de las tablas, dejo que Room 
                    // borre y recreelo para no tener errores de migración en desarrollo.
                    .fallbackToDestructiveMigration()
                    .addCallback(AppDatabaseCallback(context))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(private val context: Context) : Callback() {

        /**
         * Cuando la base de datos se crea por primera vez, disparo el proceso
         * de llenado de datos iniciales.
         */
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            Log.d("AppDatabase", "Base de datos creada. Iniciando el poblado inicial...")
            poblarSiEsNecesario()
        }

        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            Log.d("AppDatabase", "Base de datos abierta correctamente.")
        }

        /**
         * Verifico si mi base de datos está vacía. Si no hay usuarios ni productos,
         * significa que necesito insertar la data base para que la app sea funcional.
         */
        private fun poblarSiEsNecesario() {
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    val userCount = database.usuarioDao().countUsers()
                    val productCount = database.productoDao().countProducts()
                    
                    if (userCount == 0 && productCount == 0) {
                        populateDatabase(database)
                    }
                }
            }
        }

        /**
         * Aquí es donde inserto toda la información base: roles, mi usuario administrador,
         * el establecimiento principal, una mesa de prueba y el catálogo de productos.
         */
        suspend fun populateDatabase(database: AppDatabase) {
            val usuarioDao = database.usuarioDao()
            val rolDao = database.rolDao()
            val establecimientoDao = database.establecimientoDao()
            val productoDao = database.productoDao()
            val mesaDao = database.mesaDao()

            // Primero configuro los roles de mi sistema
            rolDao.insertAll(
                listOf(
                    Rol(idRol = 1, nombreRol = "Administrador"),
                    Rol(idRol = 2, nombreRol = "Usuario")
                )
            )

            // Creo el establecimiento donde funcionará totalmente
            establecimientoDao.insert(
                Establecimiento(id = 1, descEstablecimiento = "Bar Principal", direccion = "Av. Siempre Viva 123", aforo = 50)
            )

            // Registro a mis usuarios principales (Administrador y Cliente de prueba)
            val calendar = Calendar.getInstance()
            calendar.set(1999, Calendar.SEPTEMBER, 24)
            usuarioDao.insert(
                Usuario(nombre = "Axcel", apellido = "Charahua", email = "admin@entrecopas.com", pass = "Admin123", fechaNacimiento = calendar.time, genero = "Masculino", idEstablecimiento = 1, idRol = 1)
            )
            
            calendar.set(1995, Calendar.MAY, 16)
            usuarioDao.insert(
                Usuario(nombre = "Bryan", apellido = "Castillo", email = "cliente@entrecopas.com", pass = "User123", fechaNacimiento = calendar.time, genero = "Masculino", idEstablecimiento = 1, idRol = 2)
            )

            // Agrego la primera mesa para que los clientes puedan empezar a pedir
            mesaDao.insert(
                Mesa(numeroMesa = 1, capacidad = 6, idEstablecimiento = 1, estado = "Disponible")
            )

            // Finalmente, cargo mi catálogo de productos base (bebidas y licores premium)
            val productosBase = listOf(
                Producto(nombre = "Whisky THE MACALLAN 18 Años", descProducto = "Sherry Oak Botella 700ml", marca = "The Macallan", precio = 2000.0, imagen = "https://licoreriasunidas.pe/cdn/shop/files/PRODUCTOSLU_79.png?v=1787157387&width=800", stock = 5, idEstablecimiento = 1),
                Producto(nombre = "Ron LA HECHICERA Extra Añejo", descProducto = "Botella 700ml", marca = "La Hechicera", precio = 175.0, imagen = "https://licoreriasunidas.pe/cdn/shop/files/PRODUCTOSLU_78.png?v=1787156596&width=800", stock = 15, idEstablecimiento = 1),
                Producto(nombre = "Vino Tinto CABALLO LOCO N°21", descProducto = "Botella 750ml", marca = "Caballo Loco", precio = 290.0, imagen = "https://licoreriasunidas.pe/cdn/shop/files/PRODUCTOSLU_77.png?v=1787156462&width=800", stock = 10, idEstablecimiento = 1),
                Producto(nombre = "Ron DICTADOR 20 Años", descProducto = "Botella 700ml", marca = "Dictador", precio = 280.0, imagen = "https://licoreriasunidas.pe/cdn/shop/files/PRODUCTOSLU_76.png?v=1787155636&width=800", stock = 8, idEstablecimiento = 1),
                Producto(nombre = "Whisky JOHNNIE WALKER Gold Label", descProducto = "Reserve Botella 750ml", marca = "Johnnie Walker", precio = 185.0, imagen = "https://licoreriasunidas.pe/cdn/shop/files/DIADELAMADRE-2026-06-23T181356.122.png?v=1782256507&width=800", stock = 20, idEstablecimiento = 1),
                Producto(nombre = "Whisky JOHNNIE WALKER Blue Label", descProducto = "Botella 750ml", marca = "Johnnie Walker", precio = 870.0, imagen = "https://licoreriasunidas.pe/cdn/shop/files/DIADELAMADRE-2026-06-23T181635.962.png?v=1782256817&width=800", stock = 3, idEstablecimiento = 1),
                Producto(nombre = "Ron ZACAPA 23", descProducto = "Botella x 750ml", marca = "Zacapa", precio = 188.0, imagen = "https://licoreriasunidas.pe/cdn/shop/files/cuentas_ebcb6ed9-e3ec-4cbb-9379-eb477525b820.png?v=1746645806&width=800", stock = 12, idEstablecimiento = 1),
                Producto(nombre = "Champagne MOET & CHANDON", descProducto = "Imperial Botella 750ml", marca = "Moët & Chandon", precio = 350.0, imagen = "https://licoreriasunidas.pe/cdn/shop/products/champagne-moet-chandon-ice-imperial-botella-750ml-685d2f8d71.webp?v=1677358447&width=500", stock = 6, idEstablecimiento = 1),
                Producto(nombre = "Vino EL ENEMIGO Malbec", descProducto = "Botella x 750 ml", marca = "El Enemigo", precio = 95.0, imagen = "https://licoreriasunidas.pe/cdn/shop/files/VinoELENEMIGOMalbecBotella750ml.png?v=1748113174&width=800", stock = 25, idEstablecimiento = 1),
                Producto(nombre = "Tequila PATRON Silver", descProducto = "Botella 750ml", marca = "Patrón", precio = 280.0, imagen = "https://licoreriasunidas.pe/cdn/shop/products/69ababde6f474d00b133d4500ee17644.webp?v=1677796588&width=500", stock = 10, idEstablecimiento = 1)
            )

            productosBase.forEach { productoDao.insert(it) }
            Log.d("AppDatabase", "Poblado de datos completado con éxito.")
        }
    }
}