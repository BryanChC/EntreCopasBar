# Reorganización y Limpieza del Proyecto "EntreCopasBar"

Este plan detalla la reestructuración del proyecto siguiendo las mejores prácticas de Android (Package by Feature / Layered), la eliminación de espacios innecesarios y la personalización de comentarios para que reflejen una explicación propia y clara de la lógica del backend (Room/Data).

## User Review Required

> [!IMPORTANT]
> Se moverán casi todos los archivos de código fuente a nuevas ubicaciones. Esto cambiará los `import` en todo el proyecto. Se realizará un build completo al final para asegurar que todo siga funcionando.

## Proposed Changes

### 1. Reorganización de Carpetas (Data Layer)
Agruparemos todo lo relacionado con Room en un subpaquete `data.local`.

#### [NEW] `com.example.entrecopasbar.data.local.dao`
#### [NEW] `com.example.entrecopasbar.data.local.entities`
#### [NEW] `com.example.entrecopasbar.data.local.model` (para POJOs y relaciones)
#### [NEW] `com.example.entrecopasbar.data.local.db` (para `AppDatabase` y `Converters`)

### 2. Reorganización de la Capa de UI
Moveremos las Activities a sus respectivos paquetes de funcionalidades.

- `MainActivity.kt` -> `com.example.entrecopasbar.ui.main`
- `AdminActivity.kt`, `ListaMesasActivity.kt`, `AgregarMesaActivity.kt` -> `com.example.entrecopasbar.ui.admin`
- `LoginActivity.kt` ya está en `ui.login`, pero revisaremos sus dependencias.

### 3. Limpieza de Código y Comentarios
Para cada archivo:
- Eliminar espacios en blanco excesivos.
- Eliminar comentarios redundantes o autogenerados.
- Agregar comentarios explicativos en primera persona ("Yo hago esto para...", "Aquí configuro...") enfocados en la lógica del backend y la base de datos.

---

### [Data Component]

#### [MODIFY] [AppDatabase.kt](file:///C:/Users/axcel/AndroidStudioProjects/EntreCopasBar/app/src/main/java/com/example/entrecopasbar/data/AppDatabase.kt)
Mover a `data.local.db`. Actualizaré el llenado de datos inicial (`populateDatabase`) para que sea más claro y esté bien documentado por mí.

#### [MODIFY] Todos los DAOs y Entidades
Mover a sus respectivos paquetes y limpiar el código.

### [UI Component]

#### [MODIFY] [MainActivity.kt](file:///C:/Users/axcel/AndroidStudioProjects/EntreCopasBar/app/src/main/java/com/example/entrecopasbar/MainActivity.kt)
Mover a `ui.main`. Limpiar la lógica de bienvenida y navegación.

#### [MODIFY] [LoginActivity.kt](file:///C:/Users/axcel/AndroidStudioProjects/EntreCopasBar/app/src/main/java/com/example/entrecopasbar/ui/login/LoginActivity.kt)
Revisar la lógica de inicialización de la base de datos y los comentarios del video de fondo.

## Verification Plan

### Automated Tests
- Ejecutar `./gradlew :app:assembleDebug` para verificar que la compilación es exitosa tras los movimientos de archivos e imports.

### Manual Verification
- El usuario debe verificar que al abrir la app, el flujo de Login -> Home (User/Admin) siga funcionando correctamente.
