# Manual de Usuario
## Gestor de Ahorros Personales — App Android

---

## ¿Qué es Gestor de Ahorros Personales?

Gestor de Ahorros Personales es una aplicación Android que te permite registrar y controlar tus ingresos y gastos del día a día. Con ella puedes:

- Añadir cualquier ingreso o gasto en segundos.
- Ver cuánto has ganado y gastado este mes de un vistazo.
- Clasificar tus movimientos por categorías (alimentación, transporte, salario...).
- Consultar el historial completo de movimientos.
- Acceder a tus datos aunque no tengas conexión a internet.

---

## Primeros pasos

### Crear una cuenta

La primera vez que abras la app verás la pantalla de inicio de sesión.

1. Pulsa el enlace **"¿Sin cuenta? Regístrate aquí"**.
2. Rellena los campos:
   - **Nombre**: tu nombre de pila.
   - **Apellidos**: uno o dos apellidos (opcional).
   - **Email**: una dirección de correo válida. Será tu identificador de acceso.
   - **Contraseña**: mínimo 6 caracteres. Elige una contraseña segura.
   - **Confirmar contraseña**: repite la misma contraseña.
3. Pulsa **"Crear cuenta"**.
4. Si todo es correcto, entrarás directamente en el panel principal.

> **Nota:** Tu contraseña se almacena de forma cifrada. Nadie, ni siquiera los administradores, puede conocerla. Si la olvidas, deberás crear una nueva cuenta.

### Iniciar sesión

Si ya tienes cuenta:
1. Introduce tu **email** y **contraseña**.
2. Pulsa **"Iniciar sesión"**.
3. La app recordará tu sesión automáticamente. No tendrás que volver a iniciar sesión la próxima vez.

---

## Panel principal (Dashboard)

Al entrar, verás la pantalla principal con tres secciones:

### Tarjeta de resumen del mes

En la parte superior aparece una tarjeta azul con:
- **Balance**: diferencia entre ingresos y gastos del mes actual (↑ bien si es positivo).
- **Ingresos**: suma de todos tus ingresos del mes.
- **Gastos**: suma de todos tus gastos del mes.

Los datos se actualizan automáticamente cuando añades o modificas un movimiento.

### Lista de movimientos

Debajo de la tarjeta aparece la lista de todos tus movimientos, ordenados del más reciente al más antiguo.

Cada fila muestra:
- **Franja de color** (izquierda): indica la categoría del movimiento.
- **Descripción**: nombre que le pusiste al movimiento.
- **Categoría y fecha**: debajo de la descripción.
- **Importe**: en verde si es un ingreso (+), en rojo si es un gasto (−).
- **Botón de papelera**: para eliminar ese movimiento.

Pulsar sobre cualquier movimiento abrirá el formulario de edición.

### Actualizar la lista

Desliza la pantalla hacia abajo (gesto swipe-to-refresh) para sincronizar los datos con el servidor.

---

## Añadir un movimiento

Pulsa el botón **"+"** (círculo azul en la esquina inferior derecha) para abrir el formulario de nuevo movimiento.

### Campos del formulario

| Campo | Descripción |
|-------|-------------|
| **Tipo** | Selecciona INGRESO (dinero que entra) o GASTO (dinero que sale) |
| **Descripción** | Describe brevemente qué es (ej: "Nómina", "Supermercado", "Gasolina") |
| **Importe** | Cantidad en euros. Introduce solo números positivos (sin el signo €) |
| **Fecha** | Fecha del movimiento. Por defecto, la fecha de hoy. Pulsa para cambiarla |
| **Categoría** | Selecciona la categoría que mejor describe el movimiento |
| **Notas** | Campo opcional para añadir más información |

### Pasos

1. Selecciona el **tipo**: INGRESO o GASTO.
2. Escribe una **descripción** clara.
3. Introduce el **importe** (por ejemplo: `87.50`).
4. Comprueba o cambia la **fecha**.
5. Elige la **categoría** en el desplegable.
6. (Opcional) Añade **notas**.
7. Pulsa **"Guardar movimiento"**.

El movimiento aparecerá inmediatamente en la lista y el balance del mes se actualizará.

---

## Editar un movimiento

1. En la lista del dashboard, pulsa sobre el movimiento que quieres modificar.
2. El formulario se abrirá con los datos del movimiento precargados.
3. Modifica los campos que necesites.
4. Pulsa **"Guardar movimiento"**.

---

## Eliminar un movimiento

**Opción A**: En la lista, pulsa el icono de papelera (🗑) en el movimiento que deseas eliminar. Se pedirá confirmación antes de borrar.

**Opción B**: Entra en el detalle del movimiento (pulsando sobre él) y elimínalo desde el formulario.

> ⚠️ La eliminación es definitiva. No hay papelera de reciclaje.

---

## Categorías disponibles

### Ingresos
Salario · Negocio propio · Inversiones · Transferencia recibida · Préstamo recibido · Venta de artículos · Premio / regalo · Otros ingresos

### Gastos
Alimentación · Vivienda / Alquiler · Transporte · Salud · Educación · Ocio y entretenimiento · Ropa y calzado · Tecnología · Suscripciones · Restaurantes · Viajes · Seguros · Deuda / préstamo · Ahorro / fondo · Otros gastos

---

## Uso sin conexión (modo offline)

La app guarda una copia de tus datos en el dispositivo. Si no tienes conexión a internet:
- Podrás **ver** todos tus movimientos anteriores.
- Podrás **añadir** nuevos movimientos (se guardan localmente).
- Los nuevos movimientos se **sincronizarán** automáticamente con el servidor cuando recuperes la conexión y recargues la app.

---

## Cerrar sesión

Para cerrar la sesión:
1. Pulsa el menú (⋮) en la esquina superior derecha del panel principal.
2. Selecciona **"Cerrar sesión"**.
3. Serás redirigido a la pantalla de inicio de sesión.

Tu sesión se cerrará en el servidor y se borrarán los datos de sesión del dispositivo.

---

## Preguntas frecuentes

**¿Puedo usar la app en varios dispositivos?**  
Sí. Tus datos se almacenan en el servidor. Solo necesitas iniciar sesión con las mismas credenciales.

**¿Mis datos están seguros?**  
Las contraseñas se cifran con PBKDF2 (algoritmo de seguridad estándar). El token de sesión se almacena en una zona cifrada del dispositivo.

**¿Qué pasa si desinst alo la app?**  
Tus datos en el servidor no se borran. Al volver a instalar e iniciar sesión, se sincronizarán automáticamente.

**El importe se muestra en negativo aunque elegí INGRESO, ¿qué ocurre?**  
Comprueba que seleccionaste el botón de opción INGRESO (no GASTO) antes de guardar. Si ya está guardado, edita el movimiento y cambia el tipo.

**¿Puedo añadir movimientos en fechas pasadas?**  
Sí. Pulsa sobre el campo de fecha para abrir el calendario y selecciona cualquier fecha anterior.
