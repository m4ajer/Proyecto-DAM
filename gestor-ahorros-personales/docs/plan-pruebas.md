# Plan de Pruebas
## Gestor de Ahorros Personales

---

## 1. Introducción

Este documento describe el plan de pruebas del proyecto Gestor de Ahorros Personales, incluyendo los casos de prueba funcionales para la API REST y la aplicación Android, así como las pruebas de seguridad básicas.

---

## 2. Alcance

| Módulo | Incluido |
|--------|----------|
| API REST – Autenticación | ✅ |
| API REST – Categorías | ✅ |
| API REST – Movimientos | ✅ |
| App Android – Pantallas de auth | ✅ |
| App Android – Dashboard | ✅ |
| App Android – Formulario movimiento | ✅ |
| App Android – Modo offline | ✅ |
| Seguridad – Hash de contraseñas | ✅ |
| Seguridad – Acceso no autenticado | ✅ |

---

## 3. Casos de prueba — API REST

### 3.1 Autenticación

| ID | Descripción | Precondición | Pasos | Resultado esperado |
|----|-------------|--------------|-------|-------------------|
| CP-AUTH-01 | Registro con datos válidos | No existe el email | POST /api/auth/register con nombre, email y contraseña válidos | HTTP 201, respuesta con token y userId |
| CP-AUTH-02 | Registro con email ya registrado | Email existe en BD | POST /api/auth/register con email duplicado | HTTP 409, mensaje de error |
| CP-AUTH-03 | Registro sin contraseña | — | POST /api/auth/register sin campo password | HTTP 400, mensaje de validación |
| CP-AUTH-04 | Registro con contraseña corta | — | POST /api/auth/register con password de 4 chars | HTTP 400, mensaje mínimo 6 chars |
| CP-AUTH-05 | Login con credenciales correctas | Usuario registrado | POST /api/auth/login con email y password correctos | HTTP 200, token válido en respuesta |
| CP-AUTH-06 | Login con contraseña incorrecta | Usuario registrado | POST /api/auth/login con password erróneo | HTTP 401 |
| CP-AUTH-07 | Login con email no registrado | — | POST /api/auth/login con email inexistente | HTTP 401 |
| CP-AUTH-08 | Logout con token válido | Usuario autenticado | POST /api/auth/logout con Bearer token | HTTP 200, mensaje de confirmación |
| CP-AUTH-09 | Uso del token tras logout | Token invalidado | GET /api/movements con token después de logout | HTTP 401 |

### 3.2 Categorías

| ID | Descripción | Precondición | Pasos | Resultado esperado |
|----|-------------|--------------|-------|-------------------|
| CP-CAT-01 | Listar todas las categorías | Usuario autenticado | GET /api/categories con Bearer token | HTTP 200, array con 23 categorías |
| CP-CAT-02 | Filtrar categorías por GASTO | Usuario autenticado | GET /api/categories?tipo=GASTO | HTTP 200, todas con tipo=GASTO |
| CP-CAT-03 | Filtrar categorías por INGRESO | Usuario autenticado | GET /api/categories?tipo=INGRESO | HTTP 200, todas con tipo=INGRESO |
| CP-CAT-04 | Acceso sin token | — | GET /api/categories sin Authorization | HTTP 401 |

### 3.3 Movimientos — Creación

| ID | Descripción | Precondición | Pasos | Resultado esperado |
|----|-------------|--------------|-------|-------------------|
| CP-MOV-01 | Crear movimiento de gasto válido | Usuario autenticado, categoryId válido | POST /api/movements con todos los campos | HTTP 201, movimiento con ID asignado |
| CP-MOV-02 | Crear movimiento de ingreso válido | Usuario autenticado | POST /api/movements tipo INGRESO | HTTP 201 |
| CP-MOV-03 | Crear movimiento sin descripción | Usuario autenticado | POST /api/movements sin campo descripcion | HTTP 400 |
| CP-MOV-04 | Crear movimiento con importe 0 | Usuario autenticado | POST /api/movements con importe=0 | HTTP 400 |
| CP-MOV-05 | Crear movimiento con importe negativo | Usuario autenticado | POST /api/movements con importe=-50 | HTTP 400 |
| CP-MOV-06 | Crear movimiento con fecha inválida | Usuario autenticado | POST /api/movements con fecha="abc" | HTTP 400 |
| CP-MOV-07 | Crear movimiento con tipo inválido | Usuario autenticado | POST /api/movements con tipo="OTRO" | HTTP 400 |
| CP-MOV-08 | Crear movimiento sin token | — | POST /api/movements sin Authorization | HTTP 401 |

### 3.4 Movimientos — Consulta

| ID | Descripción | Precondición | Pasos | Resultado esperado |
|----|-------------|--------------|-------|-------------------|
| CP-MOV-09 | Listar movimientos del usuario | Usuario con movimientos | GET /api/movements?userId=X | HTTP 200, array de movimientos |
| CP-MOV-10 | Filtrar por fecha | Movimientos en distintas fechas | GET /api/movements?userId=X&from=2024-01-01&to=2024-06-30 | HTTP 200, solo movimientos en el rango |
| CP-MOV-11 | Filtrar por categoría | Movimientos en distintas categorías | GET /api/movements?userId=X&categoryId=9 | HTTP 200, solo movimientos de esa categoría |
| CP-MOV-12 | Usuario sin movimientos | Usuario nuevo sin movimientos | GET /api/movements?userId=X | HTTP 200, array vacío [] |
| CP-MOV-13 | No se ven movimientos de otro usuario | Dos usuarios con movimientos | GET con userId del usuario A usando token del usuario B | HTTP 200, array vacío (userId != userId del token) |

### 3.5 Movimientos — Actualización y eliminación

| ID | Descripción | Precondición | Pasos | Resultado esperado |
|----|-------------|--------------|-------|-------------------|
| CP-MOV-14 | Editar movimiento propio | Usuario autenticado, movimiento creado | PUT /api/movements/{id} con datos actualizados | HTTP 200, movimiento actualizado |
| CP-MOV-15 | Editar movimiento de otro usuario | Dos usuarios | PUT /api/movements/{id_ajeno} | HTTP 404 (no visible para otro usuario) |
| CP-MOV-16 | Editar movimiento inexistente | Usuario autenticado | PUT /api/movements/99999 | HTTP 404 |
| CP-MOV-17 | Eliminar movimiento propio | Movimiento creado | DELETE /api/movements/{id} | HTTP 200, mensaje de confirmación |
| CP-MOV-18 | Eliminar movimiento inexistente | — | DELETE /api/movements/99999 | HTTP 404 |
| CP-MOV-19 | Eliminar movimiento de otro usuario | Dos usuarios | DELETE /api/movements/{id_ajeno} | HTTP 404 |

---

## 4. Casos de prueba — App Android

### 4.1 Pantalla de Login

| ID | Descripción | Pasos | Resultado esperado |
|----|-------------|-------|-------------------|
| CP-LOGIN-01 | Login con datos correctos | Introducir email y password válidos → pulsar "Iniciar sesión" | Navega a DashboardActivity |
| CP-LOGIN-02 | Login con password vacío | Dejar el campo password vacío → pulsar login | Se muestra error "Mínimo 6 caracteres" |
| CP-LOGIN-03 | Login con email inválido | Introducir "nodomain" → pulsar login | Se muestra error "Email inválido" |
| CP-LOGIN-04 | Login con credenciales incorrectas | Email correcto, password erróneo | Se muestra Toast con "Credenciales inválidas" |
| CP-LOGIN-05 | Navegar a registro | Pulsar "¿Sin cuenta? Regístrate aquí" | Abre RegisterActivity |
| CP-LOGIN-06 | Estado de carga | Pulsar login → antes de respuesta | ProgressBar visible, botón deshabilitado |

### 4.2 Pantalla de Registro

| ID | Descripción | Pasos | Resultado esperado |
|----|-------------|-------|-------------------|
| CP-REG-01 | Registro con datos válidos | Rellenar todos los campos correctamente | Navega al Dashboard, Toast de bienvenida |
| CP-REG-02 | Registro sin nombre | Dejar nombre vacío | Error "El nombre es obligatorio" |
| CP-REG-03 | Contraseñas no coinciden | Introducir passwords diferentes | Error "Las contraseñas no coinciden" |
| CP-REG-04 | Email ya registrado | Usar email existente | Toast con "El email ya está registrado" |
| CP-REG-05 | Volver al login | Pulsar "← Volver al inicio de sesión" | Vuelve a LoginActivity |

### 4.3 Dashboard

| ID | Descripción | Pasos | Resultado esperado |
|----|-------------|-------|-------------------|
| CP-DASH-01 | Carga del dashboard | Iniciar sesión correctamente | Muestra balance, ingresos, gastos y lista |
| CP-DASH-02 | Lista vacía | Usuario sin movimientos | Mensaje "Sin movimientos" visible |
| CP-DASH-03 | Swipe-to-refresh | Deslizar la lista hacia abajo | Indicador de carga → datos actualizados |
| CP-DASH-04 | Navegar a nuevo movimiento | Pulsar FAB "+" | Abre MovementFormActivity en modo creación |
| CP-DASH-05 | Pulsar sobre un movimiento | Pulsar en un ítem de la lista | Abre MovementFormActivity en modo edición con datos precargados |
| CP-DASH-06 | Confirmar eliminación | Pulsar 🗑 en un movimiento → confirmar | Movimiento desaparece de la lista, balance actualizado |
| CP-DASH-07 | Cancelar eliminación | Pulsar 🗑 → pulsar "Cancelar" | El movimiento no se elimina |
| CP-DASH-08 | Cerrar sesión | Menú ⋮ → "Cerrar sesión" | Redirige a LoginActivity, datos de sesión borrados |

### 4.4 Formulario de Movimiento

| ID | Descripción | Pasos | Resultado esperado |
|----|-------------|-------|-------------------|
| CP-FORM-01 | Guardar movimiento válido | Rellenar todos los campos → Guardar | Vuelve al Dashboard, movimiento aparece en la lista |
| CP-FORM-02 | Guardar sin descripción | Dejar descripción vacía → Guardar | Error "Obligatorio" bajo el campo |
| CP-FORM-03 | Guardar con importe 0 | Introducir importe 0 → Guardar | Error "Importe inválido" |
| CP-FORM-04 | Abrir DatePicker | Pulsar el campo de fecha | Abre el DatePickerDialog |
| CP-FORM-05 | Seleccionar fecha pasada | Elegir una fecha de hace 1 mes | La fecha seleccionada se muestra en el campo |
| CP-FORM-06 | Editar movimiento existente | Abrir desde el Dashboard | Los campos se rellenan con los datos actuales |
| CP-FORM-07 | Volver sin guardar | Pulsar flecha ← del toolbar | Vuelve al Dashboard sin guardar cambios |

### 4.5 Modo offline

| ID | Descripción | Pasos | Resultado esperado |
|----|-------------|-------|-------------------|
| CP-OFF-01 | Ver datos sin red | Desactivar WiFi/datos → abrir app | Se muestran los movimientos de la caché local |
| CP-OFF-02 | Crear movimiento offline | Sin red → crear un movimiento | El movimiento aparece en la lista local, Toast "Guardado localmente" |
| CP-OFF-03 | Sincronización al volver online | Activar red → hacer swipe-to-refresh | Los datos se sincronizan con el servidor |

---

## 5. Pruebas de seguridad

| ID | Descripción | Método | Resultado esperado |
|----|-------------|--------|-------------------|
| CP-SEC-01 | Hash de contraseña | Inspeccionar BD tras registro | El campo password_hash no contiene la contraseña en texto plano |
| CP-SEC-02 | Salt único por usuario | Registrar dos usuarios con la misma contraseña | Los valores de salt y password_hash son diferentes |
| CP-SEC-03 | Token sin expiración de sesión activa | Invalidar token y usar en petición | HTTP 401 |
| CP-SEC-04 | Petición sin cabecera Authorization | GET /api/movements sin token | HTTP 401 |
| CP-SEC-05 | Cabecera con formato incorrecto | Authorization: "SinBearer token123" | HTTP 401 |
| CP-SEC-06 | Acceso cruzado entre usuarios | userId de userA con token de userB | Array vacío (los movimientos de A no son visibles para B) |

---

## 6. Entorno de pruebas

| Elemento | Configuración |
|----------|---------------|
| Backend | Tomcat 10.1 en localhost:8080 |
| Base de datos | MySQL 8.0 en localhost:3306, BD `gestor_ahorros` |
| Emulador Android | Pixel 6, Android 14 (API 34) |
| Dispositivo físico | Android 12 (si disponible) |
| Herramienta API | Postman 10.x |
| Java | JDK 17 |

---

## 7. Criterios de aceptación

- Todos los casos de prueba marcados como **críticos** (CP-AUTH-*, CP-SEC-*) deben pasar.
- Los casos funcionales deben tener una tasa de éxito ≥ 90%.
- No debe existir ninguna vulnerabilidad de nivel crítico (acceso no autorizado, exposición de contraseñas).
