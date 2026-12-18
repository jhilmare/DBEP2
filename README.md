# 🇵🇪 Peru Travel - App de Turismo e Itinerarios (Beta)

![Android](https://img.shields.io/badge/Platform-Android-green.svg)
![Kotlin](https://img.shields.io/badge/Language-Kotlin%202.1.0-purple.svg)
![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-blue.svg)
![Status](https://img.shields.io/badge/Status-Beta%20v0.1.0-orange.svg)
![License](https://img.shields.io/badge/License-MIT-lightgrey.svg)

**Peru Travel** es una aplicación móvil nativa para Android diseñada para acompañar a los viajeros en su exploración de los principales destinos turísticos del Perú. La aplicación funciona bajo el enfoque **Offline-First**, permitiendo consultar catálogos de destinos, guías de viaje, frases útiles, listas de equipaje y gestionar itinerarios diarios de forma 100% funcional sin conexión a internet.

> ⚠️ **Estado del Proyecto (Beta):** La versión actual `0.1.0` es una versión funcional en etapa **Beta**. Todos los datos de destinos e itinerarios funcionan localmente mediante **Room** y **DataStore** utilizando catálogos locales estructurados. La integración con servicios backend remotos y pasarela de reservas está preparada a nivel de arquitectura y se habilitará en las siguientes versiones.

---

## 🌟 Características Principales

- 🏠 **Inicio (Home):** Acceso rápido a destinos destacados, buscador dinámico y accesos a guías locales.
- 🔍 **Explorar (Explore):** Buscador de destinos por nombre o región, filtrado por categorías (*Cultura*, *Naturaleza*, *Aventura*, *Gastronomía*) y gestión de favoritos.
- 🗺️ **Planificador de Itinerarios (Planner):** Creación y gestión de viajes por fecha, agregando actividades diarias personalizadas (horarios, ubicaciones y notas), almacenadas en BD local (**Room**).
- 💖 **Mis Viajes y Favoritos (Trips):** Panel centralizado para revisar todos tus itinerarios guardados y destinos marcados como favoritos.
- 🎒 **Guía Digital Offline (Guide):**
  - **Checklist de Equipaje:** Lista interactiva con progreso, permitiendo marcar e ingresar nuevos elementos.
  - **Consejos de Viaje:** Recomendaciones regionales (soroche/altitud, clima, transporte).
  - **Frases Útiles:** Diccionario de frases esenciales en Español y Quechua.
- ⚙️ **Perfil y Preferencias (Profile):** Ajustes de moneda (`PEN` / `USD`) y modo offline guardados con **DataStore Preferences**.
- 📍 **Detalle de Destinos:** Información detallada sobre altitud (m s. n. m.), temporada ideal y accesos directos a consulta de itinerario.

---

## 🛠️ Tecnologías y Arquitectura

La aplicación está desarrollada siguiendo las buenas prácticas modernas de desarrollo en Android (**Android Jetpack**, **Clean Architecture** y patrón **MVVM / MVI** con estado reactivo unificado `UiState`).

- **Lenguaje:** [Kotlin 2.1.0](https://kotlinlang.org/)
- **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose) con **Material 3**
- **Navegación:** [Jetpack Navigation Compose](https://developer.android.com/guide/navigation/design) (Rutas Type-Safe con `@Serializable`)
- **Inyección de Dependencias:** [Hilt](https://dagger.dev/hilt/) (Dagger Hilt + KSP)
- **Persistencia de Datos Local:**
  - [Room Database](https://developer.android.com/training/data-storage/room) para entidades de viajes, itinerarios, favoritos y checklist.
  - [DataStore Preferences](https://developer.android.com/topic/libraries/architecture/datastore) para configuración del usuario.
- **Red y Serialización:** [Retrofit 2](https://square.github.io/retrofit/) + [OkHttp 4](https://square.github.io/okhttp/) + [Kotlinx Serialization](https://github.com/Kotlin/kotlinx.serialization)
- **Carga de Imágenes:** [Coil 3](https://coil-kt.github.io/coil/)
- **Pruebas Unitarias:** JUnit 4

---

## 📋 Requisitos Previos

Antes de comenzar, asegúrate de contar con los siguientes elementos instalados en tu equipo:

1. **Android Studio:** Se recomienda **Android Studio Ladybug (2024.2+)** o **Android Studio Meerkat / 2026+**.
2. **JDK:** Java Development Kit **17** (incluido por defecto en Android Studio).
3. **Android SDK:** SDK API Level **35** (Android 15) o superior.
4. **Dispositivo o Emulador:** Android 7.0 (API level 24 - Nougat) o superior.

---

## 🚀 Guía de Instalación

Sigue estos pasos para clonar, compilar y ejecutar el proyecto localmente:

### 1. Clonar el Repositorio
Abre tu terminal y ejecuta:
```bash
git clone https://github.com/tu-usuario/peru-travel-app.git
cd peru-travel-app
```

### 2. Abrir en Android Studio
1. Abre **Android Studio**.
2. Selecciona **Open** y navega hasta la carpeta del proyecto clonado (`peru-travel-app`).
3. Deja que Android Studio sincronice el proyecto mediante **Gradle** (esto descargará automáticamente las dependencias declaradas en `gradle/libs.versions.toml`).

### 3. Compilar el Proyecto desde Línea de Comandos (Opcional)
Si deseas verificar la compilación y ejecutar los unit tests desde la terminal:

- **En Windows (PowerShell / CMD):**
  ```powershell
  .\gradlew.bat assembleDebug
  .\gradlew.bat test
  ```
- **En Linux / macOS:**
  ```bash
  chmod +x gradlew
  ./gradlew assembleDebug
  ./gradlew test
  ```

---

## 📱 Guía de Uso de la Aplicación

Una vez instalada y ejecutada en tu dispositivo o emulador:

1. **Explorar Destinos:**
   - Navega a la pestaña **Explorar** desde la barra inferior.
   - Utiliza la barra de búsqueda para filtrar lugares por nombre o región (ej. *Cusco*, *Arequipa*, *Puno*).
   - Filtra por categorías como *Cultura*, *Naturaleza* o *Aventura*.
   - Toca el ícono de **Corazón** ❤️ para guardar cualquier destino en tus Favoritos.

2. **Crear y Organizar un Itinerario:**
   - Navega a la pestaña **Planificar**.
   - Presiona el botón **+ Nuevo** para crear un itinerario de viaje.
   - Ingresa el nombre del viaje (ej. *Aventura Machupicchu*), la fecha de inicio (formato `AAAA-MM-DD`) y la duración en días.
   - En la tarjeta del viaje creado, presiona **+ Actividad** para añadir lugares o tareas en un día específico.

3. **Consultar Mis Viajes:**
   - En la pestaña **Viajes**, verás de un vistazo todos tus itinerarios creados y la lista de destinos favoritos almacenados localmente.

4. **Usar la Guía Offline:**
   - Accede a **Guía digital** desde el botón de la pantalla de inicio o desde el detalle de un destino.
   - Marca los elementos que vas empacando en tu **Checklist** o agrega nuevos ítems con el botón flotante `+`.
   - Revisa la pestaña de **Consejos** para prevenir el mal de altura (soroche) y consulta **Frases** para aprender expresiones básicas en Quechua.

5. **Configurar Preferencias:**
   - En la pestaña **Perfil**, cambia la moneda preferida (`PEN` / `USD`) o activa el interruptor de **Modo sin conexión**.

---

## 📁 Estructura del Proyecto

```text
peru-travel-app/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/perutravel/app/
│   │   │   │   ├── core/           # Clases base, BD (Room), DataStore, Navegación y Design System
│   │   │   │   ├── di/             # Módulos de Inyección de Dependencias (Hilt)
│   │   │   │   ├── feature/        # Módulos por Feature (home, explore, planner, trips, guide, profile, destination)
│   │   │   │   ├── MainActivity.kt
│   │   │   │   └── PeruTravelApp.kt
│   │   │   └── AndroidManifest.xml
│   │   └── test/                   # Pruebas unitarias en JUnit 4
│   └── build.gradle.kts
├── gradle/
│   └── libs.versions.toml          # Catálogo de versiones centralizado (Version Catalog)
├── build.gradle.kts
├── gradle.properties
└── README.md
```

---

## 🗺️ Próximos Pasos (Roadmap v1.0)

- [ ] Integración con API REST remota para sincronización de catálogo de destinos.
- [ ] Sistema de Autenticación de usuarios (JWT / Firebase Auth).
- [ ] Confirmación de reservas y pasarela de pago.
- [ ] Integración de mapas interactivos offline / GPS.

---

## 📄 Licencia

Este proyecto está bajo la Licencia MIT - consulta el archivo [LICENSE](LICENSE) para más detalles.
