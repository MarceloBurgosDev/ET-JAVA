-- =====================================================
-- Base de datos: et_poo
-- =====================================================

-- CUIDADO: la siguiente línea BORRA toda la base de datos y la crea de cero
DROP DATABASE IF EXISTS et_poo;

CREATE DATABASE IF NOT EXISTS et_poo
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE et_poo;

-- =====================================================
-- 1. Tablas catálogo / entidades independientes
-- =====================================================
CREATE TABLE cliente (
    run VARCHAR(10) NOT NULL,
    nombres_cliente VARCHAR(100) NOT NULL,
    apellidos_cliente VARCHAR(100) NOT NULL,
    telefono_cliente VARCHAR(25) NOT NULL,
    correo_cliente VARCHAR(120) NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (run),          -- RUT único
    CONSTRAINT uq_cliente_correo UNIQUE (correo_cliente)   -- correo único
) ENGINE=InnoDB;

CREATE TABLE tipo_servicio (
    id_tp_servicio INT NOT NULL AUTO_INCREMENT,
    nombre_servicio VARCHAR(100) NOT NULL,
    CONSTRAINT pk_tipo_servicio PRIMARY KEY (id_tp_servicio)
) ENGINE=InnoDB;

CREATE TABLE modalidad (
    id_modalidad INT NOT NULL AUTO_INCREMENT,
    nombre_modalidad VARCHAR(100) NOT NULL,
    CONSTRAINT pk_modalidad PRIMARY KEY (id_modalidad)
) ENGINE=InnoDB;

CREATE TABLE estado (
    id_estado INT NOT NULL AUTO_INCREMENT,
    nombre_estado VARCHAR(100) NOT NULL,
    CONSTRAINT pk_estado PRIMARY KEY (id_estado)
) ENGINE=InnoDB;

-- =====================================================
-- 2. Entidad supertipo
-- =====================================================
CREATE TABLE servicio (
    id_servicio VARCHAR(6) NOT NULL,
    fecha_servicio DATE NOT NULL,
    valor_base DECIMAL(10,2) NOT NULL,
    valor_total DECIMAL(10,2) NOT NULL,
    run_cliente VARCHAR(10) NOT NULL,
    id_tp_servicio INT NOT NULL,
    id_modalidad INT NOT NULL,
    id_estado INT NOT NULL,
    CONSTRAINT pk_servicio PRIMARY KEY (id_servicio),
    CONSTRAINT fk_servicio_cliente FOREIGN KEY (run_cliente)
        REFERENCES cliente (run)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_servicio_tipo FOREIGN KEY (id_tp_servicio)
        REFERENCES tipo_servicio (id_tp_servicio)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_servicio_modalidad FOREIGN KEY (id_modalidad)
        REFERENCES modalidad (id_modalidad)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_servicio_estado FOREIGN KEY (id_estado)
        REFERENCES estado (id_estado)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- =====================================================
-- 3. Subtipos (1:1 con servicio)
-- =====================================================
CREATE TABLE servicio_seco (
    id_servicio VARCHAR(6) NOT NULL,
    cantidad INT NOT NULL,
    valor_categoria DECIMAL(10,2) NOT NULL,
    CONSTRAINT pk_servicio_seco PRIMARY KEY (id_servicio),
    CONSTRAINT fk_servicio_seco_servicio FOREIGN KEY (id_servicio)
        REFERENCES servicio (id_servicio)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE servicio_peso (
    id_servicio VARCHAR(6) NOT NULL,
    peso_kg DECIMAL(10,2) NOT NULL,
    CONSTRAINT pk_servicio_peso PRIMARY KEY (id_servicio),
    CONSTRAINT fk_servicio_peso_servicio FOREIGN KEY (id_servicio)
        REFERENCES servicio (id_servicio)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

-- =====================================================
-- 4. Datos de catálogo
--    AJUSTA el orden y los nombres al de tus enums:
--    id 1 = primera constante, id 2 = segunda, etc.
-- =====================================================
INSERT INTO tipo_servicio (id_tp_servicio, nombre_servicio) VALUES
    (1, 'PESO'),
    (2, 'SECO');

INSERT INTO modalidad (id_modalidad, nombre_modalidad) VALUES
    (1, 'NORMAL'),
    (2, 'EXPRESS');

INSERT INTO estado (id_estado, nombre_estado) VALUES
    (1, 'PENDIENTE'),
    (2, 'ENTREGADO');

-- =====================================================
-- 5. Clientes de ejemplo
--    RUT sin puntos, con guion y dígito verificador válido; teléfono con +
-- =====================================================
INSERT INTO cliente (run, nombres_cliente, apellidos_cliente, telefono_cliente, correo_cliente) VALUES
    ('12345678-5', 'Juan',          'Pérez González', '+56912345678',   'juan@correo.cl'),
    ('87654321-4', 'María',         'López Díaz',     '+56987654321',   'maria@correo.cl'),
    ('18456789-K', 'Camila Andrea', 'Rojas Soto',     '+56955556666', 'camila.rojas@ejemplo.cl');