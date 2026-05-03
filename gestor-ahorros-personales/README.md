# Gestor de Ahorros Personales

Proyecto DAM (Desarrollo de Aplicaciones Multiplataforma) — Aplicación móvil Android para la gestión de ingresos y gastos personales con backend REST en Java.

---

## Estructura del proyecto

```
gestor-ahorros-personales/
├── android-app/                   # Aplicación Android (Kotlin)
│   ├── app/
│   │   ├── build.gradle
│   │   └── src/main/
│   │       ├── AndroidManifest.xml
│   │       ├── java/com/gestorAhorros/
│   │       │   ├── GestorAhorrosApp.kt
│   │       │   ├── data/
│   │       │   │   ├── api/           # Retrofit: ApiService, RetrofitClient
│   │       │   │   ├── local/         # Room: DAOs, AppDatabase, SessionManager
│   │       │   │   └── model/         # DTOs y entidades Room
│   │       │   ├── repository/        # Repositorios (API + Room)
│   │       │   └── ui/
│   │       │       ├── auth/          # Login, Registro, Splash + ViewModel
│   │       │       ├── dashboard/     # Dashboard + Adapter + ViewModel
│   │       │       └── movement/      # Formulario movimiento + ViewModel
│   │       └── res/
│   │           ├── layout/            # Layouts XML de todas las pantallas
│   │           ├── values/            # Strings, colores, temas
│   │           ├── drawable/          # Icono y drawables
│   │           ├── menu/              # Menú del dashboard
│   │           └── xml/               # Reglas de backup
│   ├── build.gradle
│   ├── settings.gradle
│   └── gradle.properties
│
├── backend-java-rest/             # Backend REST (Java + Maven WAR)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/gestorAhorros/
│       │   ├── model/             # User, Category, Movement
│       │   ├── dao/               # UserDAO, CategoryDAO, MovementDAO
│       │   ├── servlet/           # AuthServlet, MovementServlet, CategoryServlet
│       │   └── util/              # DatabaseManager, PasswordUtil, JsonUtil,
│       │                          # TokenUtil, CorsFilter
│       ├── resources/
│       │   └── db.properties      # Configuración de base de datos
│       └── webapp/WEB-INF/
│           └── web.xml            # Descriptor de despliegue
│
├── database/
│   ├── schema_mysql.sql           # Esquema MySQL + datos iniciales
│   ├── queries.sql                # Consultas útiles (balance, resumen, análisis)
│   └── sqlite_schema.sql          # Esquema SQLite equivalente (para Room/offline)
│
├── postman/
│   └── GestorAhorros.postman_collection.json
│
├── docs/
│   ├── memoria-proyecto.md        # Memoria académica completa
│   ├── manual-instalacion.md      # Guía de instalación paso a paso
│   ├── manual-usuario.md          # Manual de uso de la app
│   └── plan-pruebas.md            # Casos de prueba funcionales y de seguridad
│
└── README.md                      # Este archivo
```

---

## Tecnologías principales

| Capa | Tecnología |
|------|-----------|
| App Android | Kotlin 1.9, AndroidX, Retrofit 2, Room, Coroutines, MVVM |
| Backend | Java 17, Jakarta Servlet API 6.0, Gson, Apache Tomcat 10 |
| Base de datos | MySQL 8.0 (servidor) + SQLite via Room (local) |
| Seguridad | PBKDF2WithHmacSHA256 + salt, Bearer Token, EncryptedSharedPreferences |

---

## Inicio rápido

### 1. Base de datos MySQL

```bash
mysql -u root -p < database/schema_mysql.sql
```

Crear usuario y ajustar credenciales en `backend-java-rest/src/main/resources/db.properties`.

### 2. Backend (compilar y desplegar)

```bash
cd backend-java-rest
mvn clean package
# Copiar target/gestor-ahorros.war a la carpeta webapps/ de Tomcat 10
```

Verificar: `http://localhost:8080/gestor-ahorros/api/categories` (con token de prueba)

### 3. App Android

1. Abrir `android-app/` con Android Studio.
2. Ajustar `BASE_URL` en `app/build.gradle`:
   - Emulador: `http://10.0.2.2:8080/gestor-ahorros/`
   - Dispositivo físico: `http://<IP_LOCAL>:8080/gestor-ahorros/`
3. Sincronizar Gradle y ejecutar.

### 4. Pruebas con Postman

Importar `postman/GestorAhorros.postman_collection.json`. Las pruebas van en orden:
1. Registro → guarda token automáticamente
2. Categorías
3. Crear / listar / editar / eliminar movimientos

---

## API REST — Referencia rápida

| Método | Endpoint | Auth | Descripción |
|--------|----------|------|-------------|
| POST | `/api/auth/register` | No | Registrar usuario |
| POST | `/api/auth/login` | No | Login → obtener token |
| POST | `/api/auth/logout` | Sí | Cerrar sesión |
| GET | `/api/categories` | Sí | Listar categorías |
| GET | `/api/movements?userId=X` | Sí | Listar movimientos |
| POST | `/api/movements` | Sí | Crear movimiento |
| PUT | `/api/movements/{id}` | Sí | Editar movimiento |
| DELETE | `/api/movements/{id}` | Sí | Eliminar movimiento |

Todas las peticiones autenticadas requieren: `Authorization: Bearer <token>`

---

## Seguridad

- **Contraseñas**: PBKDF2WithHmacSHA256, 310.000 iteraciones, salt de 128 bits aleatorio por usuario.
- **Token de sesión**: 256 bits aleatorios (Base64 URL-safe), caducidad de 24 horas.
- **Token en Android**: almacenado en `EncryptedSharedPreferences` (AES-256-GCM).
- **CORS**: filtro CorsFilter configurable por entorno.
- **Aislamiento de datos**: cada usuario solo puede ver/modificar sus propios movimientos.

---

## Documentación

| Documento | Descripción |
|-----------|-------------|
| [Memoria del proyecto](docs/memoria-proyecto.md) | Memoria académica completa (portada, objetivos, arquitectura, conclusiones...) |
| [Manual de instalación](docs/manual-instalacion.md) | Pasos detallados para MySQL, Tomcat, Android Studio y Postman |
| [Manual de usuario](docs/manual-usuario.md) | Guía de uso de la app para el usuario final |
| [Plan de pruebas](docs/plan-pruebas.md) | Casos de prueba funcionales, de integración y de seguridad |

---

## Requisitos del sistema

- **Java**: JDK 17+
- **Maven**: 3.9+
- **Tomcat**: 10.1+ (Jakarta EE 10)
- **MySQL**: 8.0+
- **Android**: API 24 (Android 7.0) o superior
- **Android Studio**: Hedgehog (2023.1) o superior

---

## Licencia

Proyecto educativo desarrollado para el Ciclo Formativo de Grado Superior en Desarrollo de Aplicaciones Multiplataforma (DAM). No apto para uso en producción sin auditoría de seguridad previa.
