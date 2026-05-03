-- ============================================================
-- Esquema MySQL - Gestor de Ahorros Personales
-- Motor: InnoDB | Codificación: utf8mb4 | Collation: utf8mb4_unicode_ci
-- Versión: 1.0.0
-- ============================================================

-- Crear base de datos si no existe
CREATE DATABASE IF NOT EXISTS gestor_ahorros
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE gestor_ahorros;

-- ============================================================
-- TABLA: users
-- Almacena los usuarios registrados en la aplicación.
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    id              INT             NOT NULL AUTO_INCREMENT,
    nombre          VARCHAR(100)    NOT NULL,
    apellidos       VARCHAR(150)    NOT NULL DEFAULT '',
    email           VARCHAR(255)    NOT NULL,
    password_hash   VARCHAR(512)    NOT NULL COMMENT 'Hash PBKDF2WithHmacSHA256 en Base64',
    salt            VARCHAR(128)    NOT NULL COMMENT 'Salt aleatorio en Base64',
    fecha_registro  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    activo          TINYINT(1)      NOT NULL DEFAULT 1 COMMENT '0=eliminado lógico',
    PRIMARY KEY (id),
    UNIQUE KEY uq_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='Usuarios registrados en la aplicación';

-- ============================================================
-- TABLA: categories
-- Catálogo de categorías de movimientos (ingresos y gastos).
-- Datos precargados con categorías comunes.
-- ============================================================
CREATE TABLE IF NOT EXISTS categories (
    id          INT             NOT NULL AUTO_INCREMENT,
    nombre      VARCHAR(100)    NOT NULL,
    tipo        ENUM('INGRESO','GASTO') NOT NULL,
    icono       VARCHAR(100)    NOT NULL DEFAULT 'ic_default',
    color_hex   CHAR(7)         NOT NULL DEFAULT '#607D8B' COMMENT 'Color HEX, ej: #FF5722',
    PRIMARY KEY (id),
    KEY idx_tipo (tipo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='Catálogo de categorías de movimientos';

-- ============================================================
-- TABLA: movements
-- Registros de ingresos y gastos de cada usuario.
-- ============================================================
CREATE TABLE IF NOT EXISTS movements (
    id          INT             NOT NULL AUTO_INCREMENT,
    user_id     INT             NOT NULL,
    category_id INT             NOT NULL,
    descripcion VARCHAR(255)    NOT NULL,
    importe     DECIMAL(10,2)   NOT NULL COMMENT 'Siempre positivo; el tipo indica ingreso/gasto',
    tipo        ENUM('INGRESO','GASTO') NOT NULL,
    fecha       DATE            NOT NULL,
    notas       TEXT                    DEFAULT NULL,
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user_id     (user_id),
    KEY idx_fecha       (fecha),
    KEY idx_category_id (category_id),
    CONSTRAINT fk_movements_user     FOREIGN KEY (user_id)     REFERENCES users(id)      ON DELETE CASCADE,
    CONSTRAINT fk_movements_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='Movimientos económicos (ingresos y gastos) por usuario';

-- ============================================================
-- DATOS INICIALES: categorías predefinidas
-- ============================================================

-- Categorías de INGRESO
INSERT INTO categories (nombre, tipo, icono, color_hex) VALUES
    ('Salario',             'INGRESO', 'ic_salary',       '#4CAF50'),
    ('Negocio propio',      'INGRESO', 'ic_business',     '#8BC34A'),
    ('Inversiones',         'INGRESO', 'ic_investment',   '#00BCD4'),
    ('Transferencia recibida', 'INGRESO', 'ic_transfer',  '#009688'),
    ('Préstamo recibido',   'INGRESO', 'ic_loan',         '#607D8B'),
    ('Venta de artículos',  'INGRESO', 'ic_sale',         '#FF9800'),
    ('Premio / regalo',     'INGRESO', 'ic_gift',         '#E91E63'),
    ('Otros ingresos',      'INGRESO', 'ic_other',        '#9E9E9E');

-- Categorías de GASTO
INSERT INTO categories (nombre, tipo, icono, color_hex) VALUES
    ('Alimentación',        'GASTO', 'ic_food',           '#F44336'),
    ('Vivienda / Alquiler', 'GASTO', 'ic_home',           '#FF5722'),
    ('Transporte',          'GASTO', 'ic_transport',      '#FF9800'),
    ('Salud',               'GASTO', 'ic_health',         '#E91E63'),
    ('Educación',           'GASTO', 'ic_education',      '#9C27B0'),
    ('Ocio y entretenimiento','GASTO','ic_entertainment', '#3F51B5'),
    ('Ropa y calzado',      'GASTO', 'ic_clothes',        '#2196F3'),
    ('Tecnología',          'GASTO', 'ic_tech',           '#00BCD4'),
    ('Suscripciones',       'GASTO', 'ic_subscription',   '#009688'),
    ('Restaurantes',        'GASTO', 'ic_restaurant',     '#FFC107'),
    ('Viajes',              'GASTO', 'ic_travel',         '#795548'),
    ('Seguros',             'GASTO', 'ic_insurance',      '#607D8B'),
    ('Deuda / préstamo',    'GASTO', 'ic_debt',           '#9E9E9E'),
    ('Ahorro / fondo',      'GASTO', 'ic_savings',        '#4CAF50'),
    ('Otros gastos',        'GASTO', 'ic_other',          '#616161');

-- ============================================================
-- USUARIO DE PRUEBA (contraseña: "password123" - SOLO DEMO)
-- En producción el hash se genera desde la aplicación.
-- La contraseña real es generada por PasswordUtil de la app.
-- ============================================================
-- INSERT INTO users (nombre, apellidos, email, password_hash, salt)
-- VALUES ('Demo', 'Usuario', 'demo@gestorahorros.com', '<hash>', '<salt>');
