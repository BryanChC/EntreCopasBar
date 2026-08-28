# EntreCopasBar 🍹

**EntreCopasBar** es una aplicación Android nativa diseñada para la gestión y pedidos de licores y bebidas premium. El proyecto está enfocado en ofrecer una experiencia de usuario elegante y fluida, integrando un catálogo interactivo, gestión de carrito, favoritos y un panel administrativo completo.

## 🚀 Características Principales

### 📱 Para el Usuario (Cliente)
- **Catálogo de Productos:** Visualización de licores premium con imágenes y precios actualizados.
- **Carrito de Compras:** Gestión dinámica de pedidos con validación de stock en tiempo real.
- **Sistema de Favoritos:** Posibilidad de marcar productos destacados.
- **Voucher de Pago:** Generación de recibos tras completar una compra simulada.
- **Perfil de Usuario:** Gestión de datos personales.

### ⚙️ Para el Administrador
- **Gestión de Inventario:** Panel para añadir, editar o eliminar productos.
- **Control de Usuarios:** Administración de cuentas y roles (Admin/Cliente).
- **Gestión de Establecimientos:** Control de sucursales y locales del bar.
- **Gestión de Mesas:** Organización y estado de las mesas del local.
- **Historial de Ventas:** Visualización detallada de todos los vouchers emitidos.

## 🛠️ Stack Tecnológico
- **Lenguaje:** Kotlin
- **Arquitectura:** MVVM (Model-View-ViewModel)
- **Base de Datos:** Room (SQLite) para persistencia local.
- **UI:** ViewBinding, DataBinding y Material Design 3.
- **Navegación:** Jetpack Navigation Component con SafeArgs.
- **Multimedia:** Glide (Carga de imágenes) y VideoView personalizado para el fondo de login.

## 📂 Estructura del Proyecto
El código ha sido organizado siguiendo las mejores prácticas de desarrollo Android, separando las capas de Datos y UI:
- `data.local`: Contiene la lógica de base de datos (DAOs, Entidades, Relaciones).
- `ui`: Organizado por módulos funcionales (main, admin, login, user).

---
**Desarrollado por Axcel Charahua**  
*Este proyecto es parte de mi portafolio personal.*
