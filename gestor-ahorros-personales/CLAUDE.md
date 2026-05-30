# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project overview

DAM academic project — an offline-first Android personal finance app (Kotlin) paired with an optional Java REST backend (Tomcat/MySQL). The Android app currently runs **fully offline** using Room; the Retrofit/ApiService layer is present for future reactivation but is not called in practice.

## Build commands

### Android app (`android-app/`)

Open `android-app/` in Android Studio or use the Gradle wrapper from within that directory:

```bash
# Debug APK
./gradlew assembleDebug

# Run instrumented tests (device/emulator required)
./gradlew connectedAndroidTest

# Run unit tests
./gradlew test
```

The compiled APK lands at `app/build/outputs/apk/debug/app-debug.apk`.

### Backend (`backend-java-rest/`)

```bash
cd backend-java-rest
mvn clean package          # produces target/gestor-ahorros.war
# Deploy: copy the WAR to <TOMCAT_HOME>/webapps/
```

### Database

```bash
mysql -u root -p < database/schema_mysql.sql
```

## Architecture

### Android (MVVM, offline-first)

```
GestorAhorrosApp (Application)
├── AppDatabase (Room singleton)         — gestor_ahorros_db (SQLite)
│   ├── UserDao / CategoryDao / MovementDao
│   └── Entities: User, Category, Movement
├── SessionManager                        — EncryptedSharedPreferences (AES-256-GCM)
└── RetrofitClient                        — initialized but unused in offline mode
```

**UI layer** (`ui/`):
- `SplashActivity` — checks `SessionManager.isLoggedIn`, routes to `LoginActivity` or `DashboardActivity`
- `auth/` — `LoginActivity`, `RegisterActivity` share a single `AuthViewModel`
- `dashboard/` — `DashboardViewModel` exposes `movimientos: LiveData<List<Movement>>` backed by a Room `Flow`; totals are recalculated after every mutation
- `movement/` — `MovementFormActivity` + `MovementFormViewModel` handle create/edit; the form receives an optional `Movement` parcel to distinguish modes

**Repository layer**:
- `AuthRepository` — local-only: verifies credentials against Room, persists session to `SessionManager`
- `MovementRepository` — wraps `MovementDao`; exposes a `Flow` for reactive UI updates and helpers for monthly totals
- `CategoryRepository` — seeds default categories on first run via `verificarCategorias()`

**Data models** (`data/model/`):
- `Movement` — dual-purpose: Room `@Entity` + Retrofit DTO (extra join fields `categoriaNombre`, `categoriaIcono`, `categoriaColor` are nullable and ignored by Room)
- `MovementRequest` — separate DTO used for create/update to keep the entity clean
- `User` — Room entity with PBKDF2 hash + salt fields; not sent to the API

### Backend (Java 17, Jakarta Servlet API 6.0)

```
servlet/   AuthServlet, CategoryServlet, MovementServlet  — one servlet per resource
dao/       UserDAO, CategoryDAO, MovementDAO               — raw JDBC against MySQL
util/      DatabaseManager (singleton), PasswordUtil, TokenUtil, JsonUtil, CorsFilter
```

Authentication uses a 256-bit random Bearer token stored server-side (24 h TTL). `CorsFilter` must be configured per environment.

## Important configuration

- **`BASE_URL`** in `android-app/app/build.gradle` (`buildConfigField`):
  - Emulator: `http://10.0.2.2:8080/gestor-ahorros/` (default)
  - Physical device: `http://<LAN_IP>:8080/gestor-ahorros/`
- **DB credentials**: `backend-java-rest/src/main/resources/db.properties`
- **Room schema migrations**: `AppDatabase` currently uses `fallbackToDestructiveMigration()` (dev only). Any schema change must bump `version` in `@Database` and add a proper `Migration` before shipping.

## Annotation processing

Room uses **KSP** (`com.google.devtools.ksp`), not KAPT. Do not add `kotlin-kapt` plugin; add new Room entities to the `@Database` `entities` array in `AppDatabase`.

## Key conventions

- ViewModels that take constructor parameters beyond `Application` use a custom factory — see existing ViewModel classes for the pattern.
- `tipo` field on `Movement` is always one of the string literals `"INGRESO"` or `"GASTO"`.
- `fecha` is stored as `yyyy-MM-dd` string in both Room and the REST API.
- ViewBinding is enabled; DataBinding is not (ignore any `databinding` artifacts in `build/` from a previous iteration).
- All repository and DAO calls are `suspend` functions and must be invoked from a coroutine scope (`viewModelScope.launch { … }`).
