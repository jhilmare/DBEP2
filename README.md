# Peru Travel - App de Turismo e Itinerarios (Beta)

![Android](https://img.shields.io/badge/Platform-Android-green.svg)
![Kotlin](https://img.shields.io/badge/Language-Kotlin%202.1.0-purple.svg)
![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-blue.svg)
![Status](https://img.shields.io/badge/Status-Beta%20v0.1.0-orange.svg)
![License](https://img.shields.io/badge/License-MIT-lightgrey.svg)

**Peru Travel** es una aplicación móvil nativa para Android diseñada para acompañar a los viajeros en su exploración de los principales destinos turísticos del Perú. La aplicación funciona bajo el enfoque **Offline-First**, permitiendo consultar catálogos de destinos, guías de viaje, frases útiles, listas de equipaje y gestionar itinerarios diarios de forma 100% funcional sin conexión a internet.

> **Estado del Proyecto (Beta v0.1.0):** Todos los datos de destinos, itinerarios, checklist, reservas y cuentas de usuario operan localmente mediante **Room v4** (con migraciones explícitas `1→2→3→4`) y **DataStore Preferences**. La capa de red con Retrofit/OkHttp está preparada para conectarse a un backend real en futuras versiones.

---

## Características Principales

- **Inicio (Home):** Acceso rápido a destinos destacados, gestión de favoritos y acceso directo a la guía digital.
- **Explorar (Explore):** Buscador dinámico por nombre, región o descripción, filtrado por categorías (*Historia*, *Cultura*, *Naturaleza*, *Aventura*, *Gastronomía*) y favoritos.
- **Detalle de Destino (Destination):** Información de altitud (m s. n. m.), temporada ideal, descripción, favoritos y accesos directos a reservas y guía digital.
- **Planificador de Itinerarios (Planner):** Creación y eliminación de viajes y actividades diarias con validaciones (`TripValidator`), persistidos en **Room**, junto con las reservas filtradas del usuario actual.
- **Mis Viajes, Reservas y Favoritos (Trips):** Panel consolidado con itinerarios guardados, reservas del usuario activo y destinos marcados como favoritos.
- **Reservas Locales (Booking):** Registro de reservas por destino con cálculo de precio total, estado (`CONFIRMED` / `CANCELLED`), filtrado por usuario autenticado y eliminación.
- **Autenticación Local y Google Sign-In (Auth):**
  - Inicio de sesión y registro por correo/contraseña local.
  - Inicio de sesión como **Invitado**.
  - **Google Sign-In** con Android Credential Manager (y selector de respaldo local), exportando nombre, correo y foto de perfil hacia la pantalla de Perfil.
- **Guía Digital Offline (Guide):**
  - **Checklist de Equipaje:** Lista interactiva con barra de progreso, marcado persistente e ítems personalizados.
  - **Consejos de Viaje:** Recomendaciones regionales (altitud, clima andino, efectivo, boletos y seguridad offline).
  - **Frases Útiles:** Expresiones básicas en Español, Quechua e Inglés.
- **Perfil y Preferencias (Profile):** Visualización de nombre, correo, foto de perfil (cargada con Coil 3 y fallback de inicial) e insignia de proveedor, contadores de viajes/favoritos y preferencias de moneda (`PEN` / `USD`), idioma y modo sin conexión en **DataStore Preferences**.

---

## Tecnologías y Arquitectura

Desarrollada siguiendo **Clean Architecture** y patrón **MVVM reactivo** con `StateFlow` unificado:

- **Lenguaje:** Kotlin (JDK 17)
- **UI Framework:** Jetpack Compose con Material 3 (paleta azulada claro/oscuro inspirada en el Lago Titicaca y la costa peruana)
- **Navegación:** Jetpack Navigation Compose (rutas type-safe con `@Serializable`)
- **Inyección de Dependencias:** Hilt (Dagger Hilt + KSP)
- **Persistencia de Datos Local:**
  - Room Database **v4** con migraciones explícitas (`destinations`, `favorites`, `trips`, `itinerary_items`, `checklist_items`, `bookings`).
  - DataStore Preferences para configuración y sesión local.
- **Autenticación e Imágenes:** Android Credential Manager + Google ID + Coil 3
- **Red y Serialización:** Retrofit 2 + OkHttp 4 + Kotlinx Serialization
- **Pruebas Unitarias:** JUnit 4 (`AppResultTest`, `AuthRepositoryTest`, `BookingRepositoryTest`, `TripValidatorTest`)

---

## Requisitos Previos

1. **Android Studio:** Android Studio Ladybug (2024.2+) o superior.
2. **JDK:** Java Development Kit **17**.
3. **Android SDK:** `compileSdk` / `targetSdk` **35**, `minSdk` **24**.

---

## Compilación y Pruebas

```powershell
# Compilar APK de depuración (Windows)
.\gradlew.bat assembleDebug

# Ejecutar pruebas unitarias
.\gradlew.bat test
```

```bash
# Linux / macOS
./gradlew assembleDebug
./gradlew test
```

---

## Estructura del Proyecto

```text
app/src/
├── main/java/com/perutravel/app/
│   ├── core/           # Common, Room v4 + Migraciones, DataStore, Design System (tema azulado), Navigation y Network
│   ├── di/             # Módulos Hilt (CoreModule, RepositoryModule)
│   ├── feature/        # auth, booking, destination, explore, guide, home, planner, profile, trips
│   ├── MainActivity.kt
│   └── PeruTravelApp.kt
└── test/               # Pruebas unitarias JUnit 4
```

---

## Próximos Pasos (Roadmap v1.0)

- [ ] Integración con API REST remota para sincronización de catálogo y reservas.
- [ ] Autenticación en backend real y configuración de OAuth Client ID de producción.
- [ ] Integración de mapas interactivos offline / GPS.
- [ ] Pruebas instrumentadas en emulador/dispositivo.

---

## Licencia

Este proyecto está bajo la Licencia MIT.
