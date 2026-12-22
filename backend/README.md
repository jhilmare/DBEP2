# Perú Travel Backend (Spring Boot + SQLite + JWT)

Backend REST independiente para la aplicación móvil **Perú Travel** enfocada en **Puno, Perú**.

## Stack
- **Spring Boot 3.4.3** (Java 17, **Gradle Kotlin DSL**)
- **Spring Web**, **Spring Security** (stateless JWT + BCrypt), **Spring Data JPA**, **Bean Validation**
- **SQLite** (`./data/perutravel.db`) con `hibernate-community-dialects` y `PRAGMA foreign_keys = ON`

## Ejecución y pruebas (local)
Desde la carpeta `backend/` (con Gradle instalado en tu PC o abriendo la carpeta en IntelliJ / Android Studio):

```powershell
cd backend
gradle bootRun
gradle test
```

Puerto por defecto: `8080` (en el emulador Android se apunta a `10.0.2.2:8080`).

## Cuentas demo iniciales (`DataSeeder`)
Solo para pruebas locales y sustentación:
- **ADMIN**: `admin@perutravel.app` / `Admin123!`
- **BUSINESS_OWNER**: `negocio@perutravel.app` / `Negocio123!`
- **USER**: `viajero@perutravel.app` / `Viajero123!`
- **VISITOR**: `visitante@perutravel.app` / `Visitante123!`

## Endpoints principales
- `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/logout`, `GET /api/auth/me`
- `GET /api/users/me`, `PUT /api/users/me`, `GET /api/users` (`ADMIN`), `PATCH /api/users/{id}/role` (`ADMIN`)
- `GET /api/places`, `GET /api/places/nearby?lat=&lng=&radiusKm=`, `GET /api/places/{id}`, `GET/POST/DELETE /api/places/{id}/favorite`, CRUD `ADMIN`
- `GET /api/businesses`, `GET /api/businesses/nearby?lat=&lng=&radiusKm=`, `GET /api/businesses/{id}`, CRUD `BUSINESS_OWNER` (propio) / `ADMIN`
- `GET/POST /api/itineraries`, `GET/PUT/DELETE /api/itineraries/{id}`, `POST/PUT/DELETE /api/itineraries/{id}/items`, `PATCH /api/itineraries/{id}/items/{itemId}/move`
- `GET /api/reviews/place/{placeId}`, `POST /api/reviews`, `PUT /api/reviews/{id}` (autor), `DELETE /api/reviews/{id}` (autor / `ADMIN`)
- `GET /api/recommendations?lat=&lng=&limit=`
