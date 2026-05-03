-- ============================================================
-- Consultas útiles - Gestor de Ahorros Personales
-- Para usar en MySQL Workbench, DBeaver o phpMyAdmin.
-- Sustituir @userId por el ID del usuario real.
-- ============================================================

USE gestor_ahorros;

-- Variable de usuario de ejemplo
SET @userId = 1;
SET @anio   = 2024;
SET @mes    = 5;


-- ============================================================
-- 1. BALANCE TOTAL DEL USUARIO
--    Devuelve suma de ingresos, suma de gastos y balance neto.
-- ============================================================
SELECT
    SUM(CASE WHEN tipo = 'INGRESO' THEN importe ELSE 0 END)  AS total_ingresos,
    SUM(CASE WHEN tipo = 'GASTO'   THEN importe ELSE 0 END)  AS total_gastos,
    SUM(CASE WHEN tipo = 'INGRESO' THEN importe ELSE -importe END) AS balance_neto
FROM movements
WHERE user_id = @userId;


-- ============================================================
-- 2. BALANCE DEL MES ACTUAL
-- ============================================================
SELECT
    SUM(CASE WHEN tipo = 'INGRESO' THEN importe ELSE 0 END)  AS ingresos_mes,
    SUM(CASE WHEN tipo = 'GASTO'   THEN importe ELSE 0 END)  AS gastos_mes,
    SUM(CASE WHEN tipo = 'INGRESO' THEN importe ELSE -importe END) AS balance_mes
FROM movements
WHERE user_id = @userId
  AND YEAR(fecha)  = YEAR(CURRENT_DATE)
  AND MONTH(fecha) = MONTH(CURRENT_DATE);


-- ============================================================
-- 3. RESUMEN MENSUAL (últimos 12 meses)
--    Agrupado por año y mes para gráficas de evolución.
-- ============================================================
SELECT
    DATE_FORMAT(fecha, '%Y-%m')                               AS mes,
    SUM(CASE WHEN tipo = 'INGRESO' THEN importe ELSE 0 END)  AS ingresos,
    SUM(CASE WHEN tipo = 'GASTO'   THEN importe ELSE 0 END)  AS gastos,
    SUM(CASE WHEN tipo = 'INGRESO' THEN importe ELSE -importe END) AS balance
FROM movements
WHERE user_id = @userId
  AND fecha >= DATE_SUB(CURRENT_DATE, INTERVAL 12 MONTH)
GROUP BY DATE_FORMAT(fecha, '%Y-%m')
ORDER BY mes DESC;


-- ============================================================
-- 4. GASTOS POR CATEGORÍA (mes especificado)
--    Útil para gráfico de tarta en la app.
-- ============================================================
SELECT
    c.nombre       AS categoria,
    c.color_hex    AS color,
    c.icono        AS icono,
    SUM(m.importe) AS total,
    ROUND(SUM(m.importe) / SUM(SUM(m.importe)) OVER () * 100, 2) AS porcentaje
FROM movements m
JOIN categories c ON m.category_id = c.id
WHERE m.user_id  = @userId
  AND m.tipo     = 'GASTO'
  AND YEAR(m.fecha)  = @anio
  AND MONTH(m.fecha) = @mes
GROUP BY c.id, c.nombre, c.color_hex, c.icono
ORDER BY total DESC;


-- ============================================================
-- 5. INGRESOS POR CATEGORÍA (mes especificado)
-- ============================================================
SELECT
    c.nombre       AS categoria,
    SUM(m.importe) AS total,
    ROUND(SUM(m.importe) / SUM(SUM(m.importe)) OVER () * 100, 2) AS porcentaje
FROM movements m
JOIN categories c ON m.category_id = c.id
WHERE m.user_id  = @userId
  AND m.tipo     = 'INGRESO'
  AND YEAR(m.fecha)  = @anio
  AND MONTH(m.fecha) = @mes
GROUP BY c.id, c.nombre
ORDER BY total DESC;


-- ============================================================
-- 6. LISTADO DE MOVIMIENTOS CON DATOS DE CATEGORÍA
--    Para la pantalla principal de la app.
-- ============================================================
SELECT
    m.id,
    m.descripcion,
    m.importe,
    m.tipo,
    m.fecha,
    m.notas,
    c.nombre    AS categoria,
    c.icono     AS cat_icono,
    c.color_hex AS cat_color
FROM movements m
JOIN categories c ON m.category_id = c.id
WHERE m.user_id = @userId
ORDER BY m.fecha DESC, m.id DESC
LIMIT 50;


-- ============================================================
-- 7. MOVIMIENTOS EN RANGO DE FECHAS
-- ============================================================
SELECT
    m.id, m.descripcion, m.importe, m.tipo, m.fecha,
    c.nombre AS categoria
FROM movements m
JOIN categories c ON m.category_id = c.id
WHERE m.user_id = @userId
  AND m.fecha BETWEEN '2024-01-01' AND '2024-12-31'
ORDER BY m.fecha DESC;


-- ============================================================
-- 8. MEDIA DE GASTO MENSUAL POR CATEGORÍA (todo el historial)
-- ============================================================
SELECT
    c.nombre AS categoria,
    ROUND(AVG(mensual), 2) AS media_mensual
FROM (
    SELECT
        m.category_id,
        DATE_FORMAT(m.fecha, '%Y-%m') AS mes,
        SUM(m.importe)                AS mensual
    FROM movements m
    WHERE m.user_id = @userId
      AND m.tipo    = 'GASTO'
    GROUP BY m.category_id, DATE_FORMAT(m.fecha, '%Y-%m')
) sub
JOIN categories c ON sub.category_id = c.id
GROUP BY c.nombre
ORDER BY media_mensual DESC;


-- ============================================================
-- 9. TOP 5 GASTOS DEL MES
-- ============================================================
SELECT
    m.descripcion,
    m.importe,
    m.fecha,
    c.nombre AS categoria
FROM movements m
JOIN categories c ON m.category_id = c.id
WHERE m.user_id  = @userId
  AND m.tipo     = 'GASTO'
  AND YEAR(m.fecha)  = YEAR(CURRENT_DATE)
  AND MONTH(m.fecha) = MONTH(CURRENT_DATE)
ORDER BY m.importe DESC
LIMIT 5;


-- ============================================================
-- 10. EVOLUCIÓN DEL BALANCE ACUMULADO (día a día, mes actual)
-- ============================================================
SELECT
    fecha,
    SUM(CASE WHEN tipo = 'INGRESO' THEN importe ELSE -importe END) AS movimiento_dia,
    SUM(SUM(CASE WHEN tipo = 'INGRESO' THEN importe ELSE -importe END))
        OVER (ORDER BY fecha ROWS UNBOUNDED PRECEDING)             AS balance_acumulado
FROM movements
WHERE user_id    = @userId
  AND YEAR(fecha)  = YEAR(CURRENT_DATE)
  AND MONTH(fecha) = MONTH(CURRENT_DATE)
GROUP BY fecha
ORDER BY fecha;
