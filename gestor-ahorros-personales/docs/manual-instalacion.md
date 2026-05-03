# Manual de Instalación y Despliegue
## Gestor de Ahorros Personales

---

## Requisitos previos

| Software | Versión mínima | Descarga |
|----------|---------------|----------|
| Java JDK | 17 LTS | https://adoptium.net/ |
| Apache Maven | 3.9.x | https://maven.apache.org/download.cgi |
| Apache Tomcat | 10.1.x | https://tomcat.apache.org/download-10.cgi |
| MySQL Server | 8.0 | https://dev.mysql.com/downloads/mysql/ |
| Android Studio | Hedgehog (2023.1) o superior | https://developer.android.com/studio |
| Postman | Cualquier versión | https://www.postman.com/downloads/ |

---

## 1. Configuración de MySQL

### 1.1 Instalación de MySQL

1. Descargar MySQL Community Server 8.0 desde https://dev.mysql.com/downloads/mysql/
2. Ejecutar el instalador y seguir el asistente.
3. Durante la instalación, anotar la contraseña del usuario `root`.

### 1.2 Crear la base de datos y el usuario

Acceder a MySQL Workbench o a la consola MySQL y ejecutar:

```sql
-- Crear base de datos
CREATE DATABASE IF NOT EXISTS gestor_ahorros
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Crear usuario específico para la app (no usar root en producción)
CREATE USER 'gestor_user'@'localhost' IDENTIFIED BY 'TuContraseñaSegura123!';

-- Otorgar permisos solo sobre la base de datos de la app
GRANT SELECT, INSERT, UPDATE, DELETE ON gestor_ahorros.* TO 'gestor_user'@'localhost';
FLUSH PRIVILEGES;
```

### 1.3 Ejecutar el esquema SQL

Desde MySQL Workbench: File → Open SQL Script → seleccionar `database/schema_mysql.sql` → ejecutar.

O desde consola:
```bash
mysql -u root -p gestor_ahorros < database/schema_mysql.sql
```

Verificar que se han creado las tablas y los datos de categorías:
```sql
USE gestor_ahorros;
SHOW TABLES;
SELECT COUNT(*) FROM categories;  -- Debe devolver 23
```

---

## 2. Configuración del backend Java REST

### 2.1 Configurar credenciales de base de datos

Editar el archivo:
```
backend-java-rest/src/main/resources/db.properties
```

Ajustar los valores:
```properties
db.url=jdbc:mysql://localhost:3306/gestor_ahorros?useSSL=false&serverTimezone=Europe/Madrid&characterEncoding=UTF-8&allowPublicKeyRetrieval=true
db.username=gestor_user
db.password=TuContraseñaSegura123!
```

### 2.2 Compilar el proyecto con Maven

Abrir una terminal en la carpeta `backend-java-rest/`:
```bash
# Limpiar y compilar generando el WAR
mvn clean package

# El archivo WAR se genera en:
# backend-java-rest/target/gestor-ahorros.war
```

Si Maven no está en el PATH, usar la ruta completa o desde IntelliJ IDEA con el panel Maven.

---

## 3. Despliegue en Apache Tomcat

### 3.1 Instalación de Tomcat 10

1. Descargar Apache Tomcat 10.1.x desde https://tomcat.apache.org/download-10.cgi (ZIP o instalador).
2. Descomprimir en una ruta sin espacios, por ejemplo `C:\tomcat10` o `/opt/tomcat10`.
3. Verificar que la variable de entorno `JAVA_HOME` apunta al JDK 17.

### 3.2 Desplegar el WAR

**Opción A (recomendada): Panel Manager**

1. Configurar un usuario de administración en `conf/tomcat-users.xml`:
```xml
<tomcat-users>
    <role rolename="manager-gui"/>
    <user username="admin" password="TuPassword" roles="manager-gui"/>
</tomcat-users>
```
2. Iniciar Tomcat: `bin/startup.bat` (Windows) o `bin/startup.sh` (Linux/Mac).
3. Abrir http://localhost:8080/manager/html
4. En la sección "Desplegar archivo WAR", seleccionar `gestor-ahorros.war` y pulsar "Desplegar".

**Opción B: Copiar directamente**

Copiar el archivo `gestor-ahorros.war` a la carpeta `webapps/` de Tomcat:
```bash
cp backend-java-rest/target/gestor-ahorros.war /opt/tomcat10/webapps/
```
Tomcat desplegará el WAR automáticamente si está en ejecución.

### 3.3 Verificar el despliegue

La API debe responder en:
```
http://localhost:8080/gestor-ahorros/api/auth/login
```

Probar con `curl`:
```bash
curl -X POST http://localhost:8080/gestor-ahorros/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"password123"}'
```

### 3.4 Logs de Tomcat

En caso de error, consultar los logs en `logs/catalina.out` (Linux) o `logs/catalina.<fecha>.log` (Windows).

---

## 4. Configuración de Android Studio

### 4.1 Abrir el proyecto

1. Abrir Android Studio.
2. Seleccionar `File → Open` y navegar hasta la carpeta `android-app/`.
3. Android Studio detectará los archivos Gradle y descargará las dependencias automáticamente.
4. Esperar a que finalice la sincronización de Gradle (puede tardar varios minutos la primera vez).

### 4.2 Ajustar la URL del backend

Editar `android-app/app/build.gradle` y cambiar la `BASE_URL` según el entorno:

```groovy
// Para emulador Android (el host es 10.0.2.2)
buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8080/gestor-ahorros/\"")

// Para dispositivo físico en la misma red WiFi
buildConfigField("String", "BASE_URL", "\"http://192.168.1.XXX:8080/gestor-ahorros/\"")
// (sustituir XXX por la IP local del ordenador donde corre Tomcat)
```

Después de modificar el archivo, sincronizar Gradle: `File → Sync Project with Gradle Files`.

### 4.3 Ejecutar en emulador

1. Abrir `Device Manager` (Tools → Device Manager).
2. Crear un AVD: elegir un dispositivo Pixel 6, sistema Android 14 (API 34), descargarlo si no está disponible.
3. Iniciar el emulador.
4. Pulsar el botón `Run` (▶) o usar `Shift+F10`.

### 4.4 Ejecutar en dispositivo físico

1. En el dispositivo Android, activar `Opciones de desarrollador` (pulsar 7 veces sobre `Número de compilación` en Ajustes → Información del teléfono).
2. Habilitar `Depuración USB` en las Opciones de desarrollador.
3. Conectar el dispositivo por USB.
4. Aceptar el permiso de depuración en el dispositivo.
5. Seleccionar el dispositivo en Android Studio y pulsar `Run`.

---

## 5. Importar la colección Postman

1. Abrir Postman.
2. Pulsar `Import` (botón en la esquina superior izquierda).
3. Seleccionar el archivo `postman/GestorAhorros.postman_collection.json`.
4. La colección aparecerá en el panel izquierdo con todas las carpetas y requests.
5. Ajustar la variable `baseUrl` si el servidor no está en `localhost:8080`:
   - Clic en los tres puntos de la colección → `Edit`.
   - Pestaña `Variables`.
   - Cambiar el `Initial value` de `baseUrl`.

### 5.1 Orden recomendado de uso

1. Ejecutar `POST Registro` (crea el usuario y guarda el token automáticamente).
2. Ejecutar `GET Todas las categorías` para obtener los IDs.
3. Ejecutar `POST Crear movimiento (GASTO)` con el categoryId deseado.
4. Ejecutar `GET Listar todos los movimientos`.
5. Probar `PUT Editar movimiento` y `DELETE Eliminar movimiento`.

---

## 6. Solución de problemas comunes

| Problema | Causa probable | Solución |
|----------|----------------|----------|
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | JAR del conector MySQL no incluido en el WAR | Verificar que la dependencia en pom.xml no tiene `<scope>provided</scope>` |
| Error 401 en todas las peticiones | Token no enviado | Asegurarse de que `RetrofitClient.setToken()` se llama tras el login |
| `Connection refused` en Android | URL del backend incorrecta | Usar `10.0.2.2` en emulador, IP local en dispositivo físico |
| Room: `IllegalStateException` | Cambio de esquema sin migración | Aumentar `version` en `@Database` o usar `fallbackToDestructiveMigration()` (solo dev) |
| Tomcat no despliega el WAR | Versión de Java incompatible | Verificar que `JAVA_HOME` apunta al JDK 17 |
| `Access denied for user 'gestor_user'` en MySQL | Contraseña incorrecta en db.properties | Verificar el campo `db.password` |
| La app no carga categorías offline | Base de datos Room vacía | Ejecutar al menos una vez con conexión para poblar la caché |
