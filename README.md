# EntreCopasBar - Especificación Técnica

## Descripción
Sistema de gestión de pedidos y catálogo para Android, desarrollado con un enfoque en arquitectura desacoplada y persistencia de datos local.

## Stack Tecnológico
*   **Lenguaje:** Kotlin (Coroutines, Flow).
*   **Persistencia:** Room Persistence Library (SQLite) con soporte para transacciones atómicas.
*   **UI/UX:** Material Design 3, ViewBinding, DataBinding.
*   **Navegación:** Jetpack Navigation Component con implementación de SafeArgs.
*   **Multimedia:** Glide (gestión de caché y memoria), custom VideoView.

## Arquitectura y Patrones
*   **MVVM (Model-View-ViewModel):** Implementación para la separación estricta de responsabilidades.
*   **Observer:** Comunicación reactiva entre capas mediante LiveData y StateFlow.
*   **Singleton:** Gestión de instancia única para el motor de base de datos.
*   **Relational Mapping:** Uso de llaves foráneas e índices en Room para garantizar la integridad referencial.

## Buenas Prácticas y Estándares
*   **Thread Safety:** Ejecución de operaciones I/O delegada a `Dispatchers.IO` para evitar el bloqueo del UI thread.
*   **Optimización de Listas:** Uso de `ListAdapter` y `DiffUtil` para un renderizado eficiente en RecyclerViews.
*   **Encapsulamiento:** Exposición de estados inmutables desde ViewModels hacia la capa de vista.
*   **Estructura de Paquetes:** Organización orientada a capas (`data.local`) y funcionalidades (`ui`).

---
**Autor:** Axcel Charahua
**Propósito:** Portfolio Técnico (Android Development)
