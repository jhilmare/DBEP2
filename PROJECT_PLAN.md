# Perú Travel — estado y plan del proyecto

## Estado actual (Fases 1–7 y Fase 9 base implementadas)

El proyecto Android base en `DBEP2` fue migrado de la plantilla `com.example.dbep` a `com.perutravel.app` manteniendo un único módulo `:app` con Kotlin DSL y Jetpack Compose.

### Cambios aplicados

- **Fase 1 (arquitectura y convenciones):** estructura por capas bajo `com.perutravel.app` (`core/common`, `core/designsystem`, `core/navigation`, `core/network`, `core/database`, `core/datastore`, `di` y `feature/{home,explore,destination,planner,trips,guide,profile,booking}`). Contratos `AppError`, `AppResult`, `UiState` y `DispatcherProvider`.
- **Fase 2 (identidad y dependencias):**
  - `rootProject.name = "PeruTravel"`, `namespace = "com.perutravel.app"`, `applicationId = "com.perutravel.app"`, nombre visible **Perú Travel**.
  - Catálogo `gradle/libs.versions.toml` actualizado con Navigation Compose, Lifecycle ViewModel/Runtime Compose, Hilt + KSP, Room + KSP, Preferences DataStore, Retrofit, OkHttp, Kotlin Serialization, Coil 3.5.0 y Material Icons Extended.
  - Se excluyen Maps SDK y Location Services hasta disponer de credenciales y pasar a la Fase 8.
  - Java compatibility actualizada a `JavaVersion.VERSION_17` (requerido por Gradle 9 / AGP 9).
- **Fase 3 (sistema visual y navegación):** tema `PeruTravelTheme` (claro/oscuro con paleta inspirada en el Perú) y barra inferior de 5 secciones (`Inicio`, `Explorar`, `Planificar`, `Viajes`, `Perfil`) con Navigation Compose type-safe.
- **Fases 4–6 (flujo local funcional):**
  - Base Room (`PeruTravelDatabase`) con entidades `destinations`, `favorites` y `trips`.
  - Catálogo local inicial claramente etiquetado como datos de demostración (`DemoDestinationCatalog`).
  - `Inicio`, `Explorar` (búsqueda y filtro por categoría), `Detalle del destino` (guardar/quitar favorito persistido en Room), `Viajes` (itinerarios y favoritos persistidos) y `Perfil` (moneda `PEN`/`USD` y modo sin conexión en DataStore).
- **Fase 7 (CRUD real de itinerarios diarios):**
  - Tabla `itinerary_items` vinculada a `trips` mediante clave foránea (`CASCADE`).
  - `TripRepository` / `TripRepositoryImpl`, `TripValidator` y `PlannerScreen` con creación/eliminación de viajes y actividades diarias vinculables a destinos.
- **Fase 9 (guía digital offline):**
  - `PeruTravelDatabase` v3 con tabla `checklist_items`.
  - `GuideLocalCatalog`, `GuideRepository` / `GuideRepositoryImpl`, `GuideViewModel` y `GuideScreen` con pestañas **Checklist** (barra de progreso, marcado persistente e ítems personalizados), **Consejos** (altura, capas, efectivo, boletos, seguridad offline) y **Frases** (español / quechua / inglés).

### Servicios y credenciales pendientes

- **Mapas/rutas (Fase 8):** clave restringida de Google Maps Platform o proveedor alternativo. No se dibujan rutas simuladas.
- **Clima:** proveedor y API key por definir.
- **Asistente IA:** endpoint y credencial administrados por un backend (nunca en el APK).
- **Usuarios y reservaciones (Fase 10):** URL y contrato del backend + autenticación. No se confirman reservas ni pagos ficticios.
- **Catálogo turístico:** fuentes verificadas para precios, horarios, distancias y disponibilidad.

### Siguientes pasos

1. Sincronizar y compilar en Android Studio (`:app:assembleDebug` y `:app:testDebugUnitTest`).
2. Fase 8: integración de mapas/rutas reales cuando se disponga de credenciales.
3. Fase 10–11: backend de reservas, autenticación, pruebas instrumentadas y optimización.
