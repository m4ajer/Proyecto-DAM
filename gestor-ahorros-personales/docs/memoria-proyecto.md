# MEMORIA DEL PROYECTO
## Gestor de Ahorros Personales
### Ciclo Formativo de Grado Superior en Desarrollo de Aplicaciones Multiplataforma (DAM)

---

**Autor:** [Nombre del alumno]  
**Tutor:** [Nombre del tutor]  
**Centro educativo:** [Nombre del centro]  
**Curso:** 2024–2025  
**Fecha de entrega:** [dd/mm/aaaa]

---

## ÍNDICE

1. [Introducción](#1-introducción)
2. [Objetivos](#2-objetivos)
3. [Requisitos funcionales y no funcionales](#3-requisitos-funcionales-y-no-funcionales)
4. [Tecnologías utilizadas](#4-tecnologías-utilizadas)
5. [Arquitectura del sistema](#5-arquitectura-del-sistema)
6. [Diseño de la base de datos](#6-diseño-de-la-base-de-datos)
7. [API REST](#7-api-rest)
8. [Diseño de interfaces](#8-diseño-de-interfaces)
9. [Planificación del proyecto](#9-planificación-del-proyecto)
10. [Plan de pruebas](#10-plan-de-pruebas)
11. [Instalación y configuración](#11-instalación-y-configuración)
12. [Conclusiones y mejoras futuras](#12-conclusiones-y-mejoras-futuras)

---

## 1. Introducción

El presente proyecto consiste en el desarrollo de una aplicación móvil Android orientada a la gestión de ahorros y gastos personales. La aplicación permite al usuario registrar ingresos y gastos, categorizarlos, y consultar estadísticas de su situación financiera personal.

El proyecto surge como respuesta a la necesidad de herramientas accesibles y sencillas que ayuden a las personas a llevar un control eficaz de sus finanzas personales. Según estudios de educación financiera en España, más del 60% de los ciudadanos no lleva ningún registro sistemático de sus gastos, lo que dificulta la planificación del ahorro.

La solución propuesta consta de dos componentes principales: una **aplicación Android nativa** desarrollada en Kotlin y un **backend REST** implementado en Java desplegado sobre Apache Tomcat 10, con base de datos MySQL como sistema de persistencia central y SQLite como almacenamiento local en el dispositivo.

---

## 2. Objetivos

### 2.1 Objetivo general

Desarrollar una aplicación móvil funcional para Android que permita a los usuarios gestionar sus ahorros y gastos personales de forma intuitiva, con sincronización de datos mediante una API REST.

### 2.2 Objetivos específicos

- Diseñar e implementar un backend REST con Java + Servlets sobre Apache Tomcat 10.
- Crear una base de datos MySQL normalizada para almacenar usuarios, movimientos y categorías.
- Desarrollar la aplicación Android con arquitectura MVVM, Retrofit para comunicación con el backend y Room para persistencia local.
- Implementar un sistema de autenticación seguro con hash PBKDF2 y tokens Bearer.
- Garantizar el funcionamiento offline de la app mediante Room + estrategia de sincronización.
- Documentar el proyecto completo para su entrega académica.

---

## 3. Requisitos funcionales y no funcionales

### 3.1 Requisitos funcionales

| ID  | Descripción |
|-----|-------------|
| RF01 | El usuario puede registrarse con nombre, apellidos, email y contraseña |
| RF02 | El usuario puede iniciar sesión con email y contraseña |
| RF03 | El usuario puede cerrar sesión |
| RF04 | El usuario puede crear movimientos (ingresos y gastos) |
| RF05 | El usuario puede consultar el listado de movimientos con filtros por fecha y categoría |
| RF06 | El usuario puede editar movimientos existentes |
| RF07 | El usuario puede eliminar movimientos |
| RF08 | El sistema muestra el balance, total de ingresos y total de gastos del mes actual |
| RF09 | El usuario puede ver el catálogo de categorías disponibles |
| RF10 | La app funciona en modo offline mostrando los últimos datos sincronizados |

### 3.2 Requisitos no funcionales

| ID  | Categoría | Descripción |
|-----|-----------|-------------|
| RNF01 | Seguridad | Las contraseñas se almacenan con hash PBKDF2WithHmacSHA256 + salt aleatorio |
| RNF02 | Seguridad | Todas las peticiones a la API (excepto registro y login) requieren token Bearer |
| RNF03 | Rendimiento | El listado de movimientos debe cargarse en menos de 2 segundos con conexión estándar |
| RNF04 | Usabilidad | La interfaz debe seguir las guías de Material Design |
| RNF05 | Disponibilidad | La app debe funcionar offline mostrando los datos en caché local |
| RNF06 | Portabilidad | La app es compatible con Android 7.0 (API 24) o superior |
| RNF07 | Mantenibilidad | El código debe estar organizado en capas (datos, dominio, presentación) |
| RNF08 | Escalabilidad | El backend debe soportar múltiples usuarios concurrentes |

---

## 4. Tecnologías utilizadas

### 4.1 Backend

| Tecnología | Versión | Uso |
|------------|---------|-----|
| Java | 17 LTS | Lenguaje de programación del servidor |
| Apache Tomcat | 10.1.x | Servidor de aplicaciones web (contendedor Servlet) |
| Jakarta Servlet API | 6.0 | Especificación de servlets para Tomcat 10 |
| Gson | 2.10.1 | Serialización y deserialización JSON |
| MySQL Connector/J | 8.0.33 | Driver JDBC para MySQL |
| Maven | 3.9.x | Gestión de dependencias y construcción |

### 4.2 Base de datos

| Tecnología | Versión | Uso |
|------------|---------|-----|
| MySQL | 8.0 | Base de datos principal del servidor |
| SQLite | (incluida en Android) | Base de datos local en el dispositivo |

### 4.3 Aplicación Android

| Tecnología | Versión | Uso |
|------------|---------|-----|
| Kotlin | 1.9.22 | Lenguaje de programación Android |
| Android SDK | API 34 (target) / API 24 (min) | Plataforma Android |
| Retrofit 2 | 2.9.0 | Cliente HTTP para la API REST |
| OkHttp | 4.12.0 | Cliente HTTP subyacente + logging |
| Gson | 2.10.1 | Conversión JSON en Retrofit |
| Room | 2.6.1 | Persistencia local SQLite con ORM |
| ViewModel + LiveData | 2.7.0 | Arquitectura MVVM |
| Coroutines | 1.7.3 | Programación asíncrona |
| EncryptedSharedPreferences | 1.1.0 | Almacenamiento seguro del token |
| Material Components | 1.11.0 | Diseño Material Design |

### 4.4 Herramientas de desarrollo

| Herramienta | Uso |
|-------------|-----|
| Android Studio Hedgehog | IDE para desarrollo Android |
| IntelliJ IDEA / Eclipse | IDE para desarrollo Java backend |
| MySQL Workbench | Gestión visual de base de datos |
| Postman | Pruebas de la API REST |
| Git | Control de versiones |

---

## 5. Arquitectura del sistema

### 5.1 Visión general

El sistema sigue una arquitectura cliente-servidor de tres capas:

```
┌─────────────────────────────────────────────────────────────────┐
│                     CLIENTE (Android)                           │
│  UI (Activities/Layouts) ←→ ViewModel ←→ Repository            │
│                                         ↓         ↓            │
│                                      API REST   Room (SQLite)   │
└──────────────────────────┬──────────────────────────────────────┘
                           │ HTTP/JSON (Bearer Token)
┌──────────────────────────▼──────────────────────────────────────┐
│                     SERVIDOR (Tomcat 10)                        │
│  Filtro CORS → Servlet → DAO → MySQL                            │
└──────────────────────────────────────────────────────────────────┘
                           │ JDBC
┌──────────────────────────▼──────────────────────────────────────┐
│                  BASE DE DATOS (MySQL 8.0)                      │
│  users │ categories │ movements                                 │
└─────────────────────────────────────────────────────────────────┘
```

### 5.2 Arquitectura del backend

El backend sigue el patrón **MVC simplificado** (sin capa de servicio explícita dada la complejidad del proyecto):

- **model**: Clases POJO que representan las entidades del dominio.
- **dao**: Acceso a base de datos mediante JDBC puro.
- **servlet**: Controladores HTTP que gestionan las peticiones y delegan en los DAOs.
- **util**: Clases auxiliares (DatabaseManager, PasswordUtil, JsonUtil, TokenUtil, CorsFilter).

### 5.3 Arquitectura de la app Android

La app sigue el patrón **MVVM (Model-View-ViewModel)** recomendado por Google:

- **data/model**: DTOs de la API y entidades Room.
- **data/api**: Interfaz Retrofit (ApiService) y configuración del cliente (RetrofitClient).
- **data/local**: DAOs Room, base de datos (AppDatabase) y SessionManager.
- **repository**: Encapsula las fuentes de datos (API + Room) y expone datos a la UI.
- **ui/**: Activities y ViewModels organizados por funcionalidad (auth, dashboard, movement).

### 5.4 Flujo de autenticación

```
Usuario           LoginActivity        AuthViewModel        AuthRepository
   │                   │                    │                    │
   │── Pulsa Login ───►│                    │                    │
   │                   │── viewModel.login ►│                    │
   │                   │                   │── repo.login() ───►│
   │                   │                   │                    │── POST /api/auth/login
   │                   │                   │                    │◄── { token, userId }
   │                   │                   │                    │── SessionManager.save()
   │                   │                   │◄── Result.success ──│
   │                   │◄── authResult ─────│                    │
   │◄── DashboardActivity ─────────────────│                    │
```

---

## 6. Diseño de la base de datos

### 6.1 Diagrama entidad-relación (simplificado)

```
┌──────────┐        ┌───────────────┐        ┌────────────────┐
│  users   │        │   movements   │        │   categories   │
├──────────┤  1   N ├───────────────┤  N   1 ├────────────────┤
│ id  (PK) │────────│ id        (PK)│────────│ id        (PK) │
│ nombre   │        │ user_id   (FK)│        │ nombre         │
│ apellidos│        │ category_id(FK)        │ tipo           │
│ email    │        │ descripcion   │        │ icono          │
│ pwd_hash │        │ importe       │        │ color_hex      │
│ salt     │        │ tipo          │        └────────────────┘
│ fecha_reg│        │ fecha         │
│ activo   │        │ notas         │
└──────────┘        │ created_at    │
                    └───────────────┘
```

### 6.2 Descripción de tablas

**users**: Almacena los usuarios registrados. La contraseña nunca se guarda en texto plano; se usa PBKDF2WithHmacSHA256 con salt aleatorio por usuario.

**categories**: Catálogo de categorías predefinido con 23 entradas (8 de INGRESO, 15 de GASTO). Es de solo lectura para los usuarios.

**movements**: Tabla principal. Cada registro corresponde a un ingreso o gasto de un usuario. El importe siempre es positivo; el campo `tipo` indica si es INGRESO o GASTO.

### 6.3 Normalización

El esquema cumple la **Tercera Forma Normal (3FN)**:
- Todas las tablas tienen clave primaria.
- No existen dependencias parciales (2FN).
- No existen dependencias transitivas (3FN).

---

## 7. API REST

### 7.1 Convenciones

- **Base URL**: `http://<servidor>:8080/gestor-ahorros/api`
- **Formato de datos**: JSON (Content-Type: application/json)
- **Autenticación**: Bearer Token en cabecera `Authorization`
- **Fechas**: formato ISO 8601 `yyyy-MM-dd`
- **Importes**: número decimal positivo

### 7.2 Endpoints

#### Autenticación

| Método | Endpoint | Descripción | Auth |
|--------|----------|-------------|------|
| POST | `/api/auth/register` | Registro de usuario | No |
| POST | `/api/auth/login` | Login y obtención de token | No |
| POST | `/api/auth/logout` | Cierre de sesión | Sí |

**POST /api/auth/register** — Request:
```json
{ "nombre": "María", "apellidos": "García", "email": "m@mail.com", "password": "Pass123" }
```
Response (201):
```json
{ "userId": 1, "nombre": "María", "email": "m@mail.com", "token": "eyJ..." }
```

**POST /api/auth/login** — Request:
```json
{ "email": "m@mail.com", "password": "Pass123" }
```
Response (200): igual que register.

#### Categorías

| Método | Endpoint | Descripción | Auth |
|--------|----------|-------------|------|
| GET | `/api/categories` | Listado completo de categorías | Sí |
| GET | `/api/categories?tipo=GASTO` | Categorías filtradas por tipo | Sí |

#### Movimientos

| Método | Endpoint | Descripción | Auth |
|--------|----------|-------------|------|
| GET | `/api/movements?userId=1` | Listado de movimientos | Sí |
| GET | `/api/movements?userId=1&categoryId=9&from=2024-01-01&to=2024-12-31` | Filtrado | Sí |
| POST | `/api/movements` | Crear movimiento | Sí |
| PUT | `/api/movements/{id}` | Actualizar movimiento | Sí |
| DELETE | `/api/movements/{id}` | Eliminar movimiento | Sí |

**POST /api/movements** — Request:
```json
{
  "categoryId": 9,
  "descripcion": "Supermercado",
  "importe": 87.50,
  "tipo": "GASTO",
  "fecha": "2024-05-15",
  "notas": "Compra semanal"
}
```

### 7.3 Códigos de estado HTTP

| Código | Significado |
|--------|-------------|
| 200 OK | Petición exitosa |
| 201 Created | Recurso creado correctamente |
| 400 Bad Request | Datos de entrada inválidos |
| 401 Unauthorized | Token ausente, inválido o expirado |
| 404 Not Found | Recurso no encontrado |
| 409 Conflict | Email ya registrado |
| 500 Internal Server Error | Error interno del servidor |

---

## 8. Diseño de interfaces

### 8.1 Pantallas de la aplicación

**SplashActivity**: Pantalla de carga con el logo de la app. Comprueba la sesión guardada y redirige a Login o Dashboard.

**LoginActivity**: Formulario con campos de email y contraseña. Incluye validación en cliente y enlace a la pantalla de registro.

**RegisterActivity**: Formulario de alta con nombre, apellidos, email y contraseña (con confirmación). Validación completa en cliente.

**DashboardActivity**: Pantalla principal. Muestra tarjeta con balance del mes (ingresos, gastos, saldo neto) y lista de movimientos recientes con swipe-to-refresh. FAB para nuevo movimiento.

**MovementFormActivity**: Formulario dual (crear/editar) con selector de tipo (INGRESO/GASTO), descripción, importe, selector de fecha (DatePickerDialog), spinner de categorías y campo de notas.

### 8.2 Paleta de colores

| Elemento | Color | Uso |
|----------|-------|-----|
| Primary | #1976D2 (Azul) | Toolbar, botones principales |
| Income color | #388E3C (Verde) | Importes de ingresos |
| Expense color | #D32F2F (Rojo) | Importes de gastos |
| Background | #F5F5F5 | Fondo general |
| Surface | #FFFFFF | Tarjetas y formularios |

---

## 9. Planificación del proyecto

### 9.1 Metodología

Se ha utilizado una metodología ágil simplificada con sprints de una semana. El tablero de tareas se gestionó con post-its y un tablero Kanban físico (o digital con Trello/GitHub Projects).

### 9.2 Diagrama de Gantt simplificado

| Semana | Tarea |
|--------|-------|
| 1 | Análisis de requisitos, diseño de BD, setup de entorno |
| 2 | Desarrollo del esquema MySQL y backend (auth + modelos) |
| 3 | Backend: endpoints de movimientos y categorías |
| 4 | Setup Android, modelos DTO, Retrofit, Room |
| 5 | Activities de autenticación (Login y Registro) |
| 6 | Dashboard y lista de movimientos |
| 7 | Formulario de movimiento, pruebas de integración |
| 8 | Ajustes, documentación y preparación de entrega |

### 9.3 Estimación de horas

| Área | Horas estimadas |
|------|----------------|
| Análisis y diseño | 10 h |
| Base de datos | 8 h |
| Backend Java REST | 25 h |
| Aplicación Android | 35 h |
| Pruebas | 10 h |
| Documentación | 12 h |
| **Total** | **100 h** |

---

## 10. Plan de pruebas

Ver documento completo en [plan-pruebas.md](plan-pruebas.md).

### 10.1 Tipos de pruebas realizadas

- **Pruebas unitarias**: Validación de PasswordUtil (hash y verificación de contraseñas).
- **Pruebas de integración**: Verificación de comunicación entre Backend y MySQL.
- **Pruebas de API**: Colección Postman con scripts de test para todos los endpoints.
- **Pruebas de interfaz**: Pruebas manuales en emulador Android (API 24, 30, 34) y dispositivo físico.
- **Prueba offline**: Desactivar WiFi y verificar que se muestran datos locales.

---

## 11. Instalación y configuración

Ver documento completo en [manual-instalacion.md](manual-instalacion.md).

### 11.1 Resumen de pasos

1. Instalar MySQL 8.0 y ejecutar `database/schema_mysql.sql`.
2. Crear usuario de base de datos y ajustar `backend-java-rest/src/main/resources/db.properties`.
3. Construir el WAR con Maven (`mvn clean package`) y desplegarlo en Tomcat 10.
4. Abrir el proyecto Android en Android Studio, ajustar `BASE_URL` y ejecutar.

---

## 12. Conclusiones y mejoras futuras

### 12.1 Conclusiones

El proyecto ha cumplido satisfactoriamente todos los objetivos planteados. Se ha desarrollado una aplicación móvil Android funcional con backend REST, base de datos MySQL y capacidad offline, aplicando los conocimientos adquiridos durante el ciclo formativo en áreas como programación, bases de datos, desarrollo de interfaces y arquitecturas cliente-servidor.

Los principales aprendizajes obtenidos han sido:
- La importancia de la arquitectura en capas para mantener el código limpio y testeable.
- El manejo de operaciones asíncronas en Android con Coroutines y ViewModel.
- La seguridad en el almacenamiento de contraseñas (PBKDF2 + salt).
- La gestión de la sincronización online/offline con Room y Retrofit.

### 12.2 Mejoras futuras

1. **Autenticación JWT**: Sustituir los tokens en memoria por JSON Web Tokens con expiración configurable.
2. **Gráficas de análisis**: Añadir gráfico de tarta (gastos por categoría) y gráfico de líneas (evolución mensual) usando MPAndroidChart.
3. **Presupuestos**: Permitir al usuario definir presupuestos mensuales por categoría y recibir alertas al superarlos.
4. **Exportación a CSV/PDF**: Exportar el listado de movimientos en formato CSV o PDF para importar en Excel u otras herramientas.
5. **Notificaciones push**: Recordatorios periódicos para registrar gastos (Firebase Cloud Messaging).
6. **Autenticación biométrica**: Login con huella dactilar o Face ID mediante BiometricPrompt API.
7. **Modo multi-usuario en la misma familia**: Compartir presupuesto familiar entre varios usuarios.
8. **Sincronización con banco**: Importación de movimientos desde extractos bancarios (OFX/CSV).
9. **Pruebas automatizadas**: Implementar test unitarios con JUnit y tests de instrumentación con Espresso.
10. **Contenedor Docker**: Dockerizar el backend y la base de datos para simplificar el despliegue.
