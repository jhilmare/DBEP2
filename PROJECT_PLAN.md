# Perú Travel — Estado y Plan del Proyecto

## Estado actual (Módulos locales y arquitectura v0.1.0 completos)

El proyecto Android en `DBEP2` (`com.perutravel.app`) está estructurado en un único módulo `:app` con Kotlin DSL, Jetpack Compose, Hilt, Room v4 y DataStore Preferences.

### Cambios implementados

- **Arquitectura base (`core/` y `di/`):**
  - Capas `core/common`, `core/designsystem`, `core/navigation`, `core/network`, `core/database`, `core/datastore` y `di` (`CoreModule`, `RepositoryModule`).
  - Contratos `AppError`, `AppResult`, `UiState` y `DispatcherProvider`.
  - 9 módulos `feature/`: `auth`, `booking`, `destination`, `explore`, `guide`, `home`, `planner`, `profile`, `trips`.
- **Sistema visual y navegación:**
  - `PeruTravelTheme` (claro/oscuro) con **paleta azulada** inspirada en el Lago Titicaca, el cielo andino y la costa peruana.
  - Navegación type-safe con `@Serializable` en 10 rutas: 5 de barra inferior (`Inicio`, `Explorar`, `Planificar`, `Viajes`, `Perfil`) y 5 secundarias (`DestinationDetail`, `Guide`, `Booking`, `Login`, `Register`).
- **Base de datos local (`PeruTravelDatabase` v4):**
  - 6 entidades: `destinations`, `favorites`, `trips`, `itinerary_items` (FK a `trips` con `CASCADE`), `checklist_items` y `bookings`.
  - Migraciones explícitas (`MIGRATION_1_2`, `MIGRATION_2_3`, `MIGRATION_3_4`) en reemplazo de `fallbackToDestructiveMigration()`.
- **Catálogo, exploración y favoritos (`home`, `explore`, `destination`):**
  - Catálogo inicial de demostración (`DemoDestinationCatalog`) con 6 destinos marcados con `isDemoData = true`.
  - Búsqueda por texto y filtro por categoría en tiempo real, y favoritos persistidos en Room.
- **Planificador y vista de viajes (`planner`, `trips`):**
  - CRUD real de viajes y actividades diarias con validaciones en `TripValidator`.
  - Filtrado de reservas por usuario autenticado aplicado de forma consistente en `BookingViewModel`, `PlannerViewModel` y `TripsViewModel`.
- **Reservas locales (`booking`):**
  - Creación, listado, cancelación (`CANCELLED`) y eliminación de reservas persistidas en Room.
- **Autenticación y perfil (`auth`, `profile`):**
  - Login/registro local por correo, modo Invitado e inicio de sesión con Google vía Android Credential Manager (con selector de respaldo local).
  - Visualización de **nombre**, **correo**, **proveedor** y **foto de perfil de Google** (cargada con Coil 3 y fallback de inicial) en `ProfileScreen`.
  - Preferencias de moneda (`PEN`/`USD`), idioma y modo sin conexión en `PreferencesDataStore`.
- **Guía digital offline (`guide`):**
  - Checklist con progreso persistente e ítems personalizados, 5 consejos regionales y 6 frases en Español / Quechua / Inglés.
- **Pruebas unitarias (`app/src/test/`):**
  - `AppResultTest`, `AuthRepositoryTest`, `BookingRepositoryTest` y `TripValidatorTest`.

### Servicios y credenciales pendientes para producción

- **Mapas/rutas:** API key restringida de proveedor de mapas.
- **Backend y autenticación real:** Endpoint REST confirmado, hashing seguro/JWT en servidor y OAuth Client ID real de Google.
- **Catálogo turístico y reservas reales:** Fuentes verificadas para precios, horarios y pasarela de pagos.
