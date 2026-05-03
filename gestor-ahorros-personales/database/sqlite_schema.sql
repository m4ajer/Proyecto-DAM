-- ============================================================
-- Esquema SQLite - Gestor de Ahorros Personales
-- Versión local/offline para Room (Android) y pruebas.
--
-- SQLite no soporta: ENUM, CHARACTER SET, AUTO_INCREMENT (usa
-- INTEGER PRIMARY KEY AUTOINCREMENT), ENGINE ni COLLATE complejo.
-- Room genera este esquema automáticamente desde las @Entity,
-- pero este archivo sirve como referencia y para pruebas manuales.
-- ============================================================

PRAGMA journal_mode = WAL;
PRAGMA foreign_keys = ON;

-- ============================================================
-- TABLA: categories
-- ============================================================
CREATE TABLE IF NOT EXISTS categories (
    id          INTEGER     NOT NULL PRIMARY KEY AUTOINCREMENT,
    nombre      TEXT        NOT NULL,
    tipo        TEXT        NOT NULL CHECK(tipo IN ('INGRESO','GASTO')),
    icono       TEXT        NOT NULL DEFAULT 'ic_default',
    color_hex   TEXT        NOT NULL DEFAULT '#607D8B'
);

-- ============================================================
-- TABLA: movements
-- En modo offline el user_id es siempre 1 (un único usuario local).
-- La columna sync_status permite saber si el registro está pendiente
-- de sincronización con el backend cuando vuelva la conexión.
-- ============================================================
CREATE TABLE IF NOT EXISTS movements (
    id              INTEGER     NOT NULL PRIMARY KEY AUTOINCREMENT,
    remote_id       INTEGER     DEFAULT NULL COMMENT 'ID en el servidor tras sincronización',
    user_id         INTEGER     NOT NULL DEFAULT 1,
    category_id     INTEGER     NOT NULL,
    descripcion     TEXT        NOT NULL,
    importe         REAL        NOT NULL CHECK(importe > 0),
    tipo            TEXT        NOT NULL CHECK(tipo IN ('INGRESO','GASTO')),
    fecha           TEXT        NOT NULL,   -- formato ISO: yyyy-MM-dd
    notas           TEXT        DEFAULT '',
    created_at      TEXT        NOT NULL DEFAULT (datetime('now')),
    sync_status     TEXT        NOT NULL DEFAULT 'PENDING'
                                CHECK(sync_status IN ('PENDING','SYNCED','CONFLICT')),
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT
);

-- Índices para mejorar rendimiento en consultas frecuentes
CREATE INDEX IF NOT EXISTS idx_mov_fecha       ON movements(fecha);
CREATE INDEX IF NOT EXISTS idx_mov_category_id ON movements(category_id);
CREATE INDEX IF NOT EXISTS idx_mov_tipo        ON movements(tipo);

-- ============================================================
-- DATOS INICIALES: categorías (igual que MySQL)
-- ============================================================
INSERT OR IGNORE INTO categories (nombre, tipo, icono, color_hex) VALUES
    ('Salario',               'INGRESO', 'ic_salary',       '#4CAF50'),
    ('Negocio propio',        'INGRESO', 'ic_business',     '#8BC34A'),
    ('Inversiones',           'INGRESO', 'ic_investment',   '#00BCD4'),
    ('Transferencia recibida','INGRESO', 'ic_transfer',     '#009688'),
    ('Préstamo recibido',     'INGRESO', 'ic_loan',         '#607D8B'),
    ('Venta de artículos',    'INGRESO', 'ic_sale',         '#FF9800'),
    ('Premio / regalo',       'INGRESO', 'ic_gift',         '#E91E63'),
    ('Otros ingresos',        'INGRESO', 'ic_other',        '#9E9E9E'),
    ('Alimentación',          'GASTO',   'ic_food',         '#F44336'),
    ('Vivienda / Alquiler',   'GASTO',   'ic_home',         '#FF5722'),
    ('Transporte',            'GASTO',   'ic_transport',    '#FF9800'),
    ('Salud',                 'GASTO',   'ic_health',       '#E91E63'),
    ('Educación',             'GASTO',   'ic_education',    '#9C27B0'),
    ('Ocio y entretenimiento','GASTO',   'ic_entertainment','#3F51B5'),
    ('Ropa y calzado',        'GASTO',   'ic_clothes',      '#2196F3'),
    ('Tecnología',            'GASTO',   'ic_tech',         '#00BCD4'),
    ('Suscripciones',         'GASTO',   'ic_subscription', '#009688'),
    ('Restaurantes',          'GASTO',   'ic_restaurant',   '#FFC107'),
    ('Viajes',                'GASTO',   'ic_travel',       '#795548'),
    ('Seguros',               'GASTO',   'ic_insurance',    '#607D8B'),
    ('Deuda / préstamo',      'GASTO',   'ic_debt',         '#9E9E9E'),
    ('Ahorro / fondo',        'GASTO',   'ic_savings',      '#4CAF50'),
    ('Otros gastos',          'GASTO',   'ic_other',        '#616161');

-- ============================================================
-- CONSULTAS DE EJEMPLO PARA SQLITE
-- ============================================================

-- Balance total
-- SELECT
--     SUM(CASE WHEN tipo='INGRESO' THEN importe ELSE 0 END)           AS total_ingresos,
--     SUM(CASE WHEN tipo='GASTO'   THEN importe ELSE 0 END)           AS total_gastos,
--     SUM(CASE WHEN tipo='INGRESO' THEN importe ELSE -importe END)    AS balance_neto
-- FROM movements;

-- Gastos por categoría del mes actual
-- SELECT c.nombre, SUM(m.importe) AS total
-- FROM movements m
-- JOIN categories c ON m.category_id = c.id
-- WHERE m.tipo = 'GASTO'
--   AND strftime('%Y-%m', m.fecha) = strftime('%Y-%m', 'now')
-- GROUP BY c.nombre
-- ORDER BY total DESC;

-- Registros pendientes de sincronización
-- SELECT * FROM movements WHERE sync_status = 'PENDING' ORDER BY created_at;
