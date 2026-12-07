-- =====================================================================
--  IS388 - Laboratorio 14 - Sistema de Gestion de Atenciones Medicas
--  Script de creacion del esquema para MySQL 8.4
--  Uso: mysql -u root -p < schema.sql
-- =====================================================================

CREATE DATABASE IF NOT EXISTS atenciones_medicas
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE atenciones_medicas;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS atencion;
DROP TABLE IF EXISTS medico_especialidad;
DROP TABLE IF EXISTS especialidad;
DROP TABLE IF EXISTS empleado;
DROP TABLE IF EXISTS paciente;
DROP TABLE IF EXISTS usuario;
DROP TABLE IF EXISTS persona;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- Persona
-- ---------------------------------------------------------------------
CREATE TABLE persona (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    nombre            VARCHAR(120) NOT NULL,
    email             VARCHAR(150) NOT NULL,
    dni               VARCHAR(8),
    telefono          VARCHAR(20),
    fecha_nacimiento  DATE,
    estado            VARCHAR(10)  NOT NULL DEFAULT 'ACTIVO',
    creado_en         DATETIME(6)  NOT NULL,
    actualizado_en    DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_persona_email UNIQUE (email),
    CONSTRAINT uk_persona_dni UNIQUE (dni)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Usuario (credenciales)
-- ---------------------------------------------------------------------
CREATE TABLE usuario (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    persona_id     BIGINT       NOT NULL,
    usuario        VARCHAR(60)  NOT NULL,
    contrasena     VARCHAR(100) NOT NULL,
    estado         VARCHAR(10)  NOT NULL DEFAULT 'ACTIVO',
    ultimo_acceso  DATETIME(6),
    creado_en      DATETIME(6)  NOT NULL,
    actualizado_en DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_usuario_usuario UNIQUE (usuario),
    CONSTRAINT uk_usuario_persona UNIQUE (persona_id),
    CONSTRAINT fk_usuario_persona FOREIGN KEY (persona_id) REFERENCES persona (id)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Paciente
-- ---------------------------------------------------------------------
CREATE TABLE paciente (
    id                      BIGINT       NOT NULL AUTO_INCREMENT,
    persona_id              BIGINT       NOT NULL,
    rol                     VARCHAR(15)  NOT NULL DEFAULT 'PACIENTE',
    numero_historia_clinica VARCHAR(20)  NOT NULL,
    grupo_sanguineo         VARCHAR(5),
    alergias                VARCHAR(200),
    estado                  VARCHAR(10)  NOT NULL DEFAULT 'ACTIVO',
    fecha_registro          DATE         NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_paciente_persona UNIQUE (persona_id),
    CONSTRAINT uk_paciente_historia UNIQUE (numero_historia_clinica),
    CONSTRAINT fk_paciente_persona FOREIGN KEY (persona_id) REFERENCES persona (id)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Empleado (MEDICO / ADMIN)
-- ---------------------------------------------------------------------
CREATE TABLE empleado (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    persona_id          BIGINT       NOT NULL,
    rol                 VARCHAR(15)  NOT NULL,
    codigo_empleado     VARCHAR(20)  NOT NULL,
    cargo               VARCHAR(80),
    codigo_colegiatura  VARCHAR(20),
    fecha_ingreso       DATE,
    estado              VARCHAR(10)  NOT NULL DEFAULT 'ACTIVO',
    PRIMARY KEY (id),
    CONSTRAINT uk_empleado_persona UNIQUE (persona_id),
    CONSTRAINT uk_empleado_codigo UNIQUE (codigo_empleado),
    CONSTRAINT uk_empleado_colegiatura UNIQUE (codigo_colegiatura),
    CONSTRAINT fk_empleado_persona FOREIGN KEY (persona_id) REFERENCES persona (id)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Especialidad
-- ---------------------------------------------------------------------
CREATE TABLE especialidad (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    nombre      VARCHAR(100) NOT NULL,
    descripcion VARCHAR(250),
    estado      VARCHAR(10)  NOT NULL DEFAULT 'ACTIVO',
    PRIMARY KEY (id),
    CONSTRAINT uk_especialidad_nombre UNIQUE (nombre)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Medico - Especialidad (N:M)
-- ---------------------------------------------------------------------
CREATE TABLE medico_especialidad (
    id                BIGINT      NOT NULL AUTO_INCREMENT,
    empleado_id       BIGINT      NOT NULL,
    especialidad_id   BIGINT      NOT NULL,
    estado            VARCHAR(10) NOT NULL DEFAULT 'ACTIVO',
    fecha_asignacion  DATE        NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_medico_especialidad UNIQUE (empleado_id, especialidad_id),
    CONSTRAINT fk_medico_esp_empleado FOREIGN KEY (empleado_id) REFERENCES empleado (id),
    CONSTRAINT fk_medico_esp_especialidad FOREIGN KEY (especialidad_id) REFERENCES especialidad (id)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Atencion
-- ---------------------------------------------------------------------
CREATE TABLE atencion (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    fecha            DATETIME(6)   NOT NULL,
    motivo           VARCHAR(300)  NOT NULL,
    diagnostico      VARCHAR(1000),
    observaciones    VARCHAR(1000),
    estado           VARCHAR(15)   NOT NULL DEFAULT 'REGISTRADA',
    costo            DECIMAL(10, 2),
    paciente_id      BIGINT        NOT NULL,
    empleado_id      BIGINT        NOT NULL,
    especialidad_id  BIGINT,
    creado_en        DATETIME(6)   NOT NULL,
    actualizado_en   DATETIME(6),
    PRIMARY KEY (id),
    INDEX idx_atencion_fecha (fecha),
    INDEX idx_atencion_medico (empleado_id),
    INDEX idx_atencion_paciente (paciente_id),
    CONSTRAINT fk_atencion_paciente FOREIGN KEY (paciente_id) REFERENCES paciente (id),
    CONSTRAINT fk_atencion_medico FOREIGN KEY (empleado_id) REFERENCES empleado (id),
    CONSTRAINT fk_atencion_especialidad FOREIGN KEY (especialidad_id) REFERENCES especialidad (id)
) ENGINE = InnoDB;
