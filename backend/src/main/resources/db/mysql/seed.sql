-- =====================================================================
--  IS388 - Laboratorio 14 - Datos de demostracion (MySQL 8.4)
--  Ejecutar despues de schema.sql:
--      mysql -u root -p atenciones_medicas < seed.sql
--
--  Contrasenas (BCrypt, strength 10):
--    Admin123*     -> $2a$10$FBRpzYa9/aCXe1Ept3tsaOVEuOMRanP6nWYdwt8V8LoHSjoYBvYfa
--    Medico123*    -> $2a$10$2cao4aE/0qSCYK46RCrn1uf4LkVPQHs3OVagjOv3XgZ5EVxnpc3n.
--    Paciente123*  -> $2a$10$GpXEKs6NogHP4hc43/HyTOYcMxaqmGCj4yZbwaNrU/c0pTBxDbeoe
-- =====================================================================

USE atenciones_medicas;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE atencion;
TRUNCATE TABLE medico_especialidad;
TRUNCATE TABLE especialidad;
TRUNCATE TABLE empleado;
TRUNCATE TABLE paciente;
TRUNCATE TABLE usuario;
TRUNCATE TABLE persona;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- Personas
-- ---------------------------------------------------------------------
INSERT INTO persona (id, nombre, email, dni, telefono, fecha_nacimiento, estado, creado_en) VALUES
(1, 'Lucia Quispe Huaman',        'admin@clinica.test',     '70000001', '966111222', '1985-03-12', 'ACTIVO', NOW(6)),
(2, 'Carlos Mendoza Rojas',       'medico@clinica.test',    '70000002', '966222333', '1979-07-25', 'ACTIVO', NOW(6)),
(3, 'Ana Torres Vega',            'medico2@clinica.test',   '70000003', '966333444', '1988-11-04', 'ACTIVO', NOW(6)),
(4, 'Jose Luis Ramos Paredes',    'paciente@clinica.test',  '70000004', '966444555', '1994-01-18', 'ACTIVO', NOW(6)),
(5, 'Maria Fernanda Castro Diaz', 'paciente2@clinica.test', '70000005', '966555666', '2001-09-30', 'ACTIVO', NOW(6));

-- ---------------------------------------------------------------------
-- Usuarios
-- ---------------------------------------------------------------------
INSERT INTO usuario (id, persona_id, usuario, contrasena, estado, creado_en) VALUES
(1, 1, 'admin',     '$2a$10$FBRpzYa9/aCXe1Ept3tsaOVEuOMRanP6nWYdwt8V8LoHSjoYBvYfa', 'ACTIVO', NOW(6)),
(2, 2, 'medico',    '$2a$10$2cao4aE/0qSCYK46RCrn1uf4LkVPQHs3OVagjOv3XgZ5EVxnpc3n.', 'ACTIVO', NOW(6)),
(3, 3, 'medico2',   '$2a$10$2cao4aE/0qSCYK46RCrn1uf4LkVPQHs3OVagjOv3XgZ5EVxnpc3n.', 'ACTIVO', NOW(6)),
(4, 4, 'paciente',  '$2a$10$GpXEKs6NogHP4hc43/HyTOYcMxaqmGCj4yZbwaNrU/c0pTBxDbeoe', 'ACTIVO', NOW(6)),
(5, 5, 'paciente2', '$2a$10$GpXEKs6NogHP4hc43/HyTOYcMxaqmGCj4yZbwaNrU/c0pTBxDbeoe', 'ACTIVO', NOW(6));

-- ---------------------------------------------------------------------
-- Pacientes
-- ---------------------------------------------------------------------
INSERT INTO paciente (id, persona_id, rol, numero_historia_clinica, grupo_sanguineo, alergias, estado, fecha_registro) VALUES
(1, 4, 'PACIENTE', 'HC-2026-0001', 'O+', 'Penicilina', 'ACTIVO', DATE_SUB(CURDATE(), INTERVAL 3 MONTH)),
(2, 5, 'PACIENTE', 'HC-2026-0002', 'A-', 'Ninguna',    'ACTIVO', DATE_SUB(CURDATE(), INTERVAL 3 MONTH));

-- ---------------------------------------------------------------------
-- Empleados
-- ---------------------------------------------------------------------
INSERT INTO empleado (id, persona_id, rol, codigo_empleado, cargo, codigo_colegiatura, fecha_ingreso, estado) VALUES
(1, 1, 'ADMIN',  'EMP-0001', 'Administrador del sistema', NULL,          DATE_SUB(CURDATE(), INTERVAL 2 YEAR), 'ACTIVO'),
(2, 2, 'MEDICO', 'EMP-0002', 'Medico cardiologo',         'CMP-45871',   DATE_SUB(CURDATE(), INTERVAL 2 YEAR), 'ACTIVO'),
(3, 3, 'MEDICO', 'EMP-0003', 'Medica pediatra',           'CMP-51234',   DATE_SUB(CURDATE(), INTERVAL 2 YEAR), 'ACTIVO');

-- ---------------------------------------------------------------------
-- Especialidades
-- ---------------------------------------------------------------------
INSERT INTO especialidad (id, nombre, descripcion, estado) VALUES
(1, 'Medicina General', 'Atencion primaria y consulta ambulatoria',            'ACTIVO'),
(2, 'Cardiologia',      'Diagnostico y tratamiento de enfermedades cardiovasculares', 'ACTIVO'),
(3, 'Pediatria',        'Atencion integral de ninos y adolescentes',           'ACTIVO'),
(4, 'Dermatologia',     'Enfermedades de la piel, cabello y unas',             'ACTIVO'),
(5, 'Traumatologia',    'Lesiones del aparato locomotor',                      'ACTIVO');

-- ---------------------------------------------------------------------
-- Asignacion de especialidades (N:M)
-- ---------------------------------------------------------------------
INSERT INTO medico_especialidad (id, empleado_id, especialidad_id, estado, fecha_asignacion) VALUES
(1, 2, 1, 'ACTIVO', DATE_SUB(CURDATE(), INTERVAL 6 MONTH)),
(2, 2, 2, 'ACTIVO', DATE_SUB(CURDATE(), INTERVAL 6 MONTH)),
(3, 3, 3, 'ACTIVO', DATE_SUB(CURDATE(), INTERVAL 6 MONTH)),
(4, 3, 4, 'ACTIVO', DATE_SUB(CURDATE(), INTERVAL 6 MONTH));

-- ---------------------------------------------------------------------
-- Atenciones de ejemplo
-- ---------------------------------------------------------------------
INSERT INTO atencion (id, fecha, motivo, diagnostico, observaciones, estado, costo,
                      paciente_id, empleado_id, especialidad_id, creado_en) VALUES
(1, TIMESTAMP(CURDATE(), '09:00:00'), 'Dolor precordial al esfuerzo', 'Angina estable',
    'Se solicita prueba de esfuerzo', 'ATENDIDA', 120.00, 1, 2, 2, NOW(6)),
(2, TIMESTAMP(CURDATE(), '11:30:00'), 'Control de presion arterial', 'Hipertension controlada',
    'Continuar tratamiento', 'REGISTRADA', 80.00, 1, 2, 1, NOW(6)),
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '10:15:00'), 'Fiebre y malestar general',
    'Infeccion viral aguda', 'Hidratacion y reposo', 'ATENDIDA', 90.00, 2, 3, 3, NOW(6)),
(4, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '16:45:00'), 'Erupcion cutanea en brazos',
    'Dermatitis de contacto', 'Evitar alergeno y crema topica', 'ATENDIDA', 110.00, 2, 3, 4, NOW(6)),
(5, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 7 DAY), '08:30:00'), 'Palpitaciones nocturnas',
    'Arritmia leve', 'Monitoreo con Holter', 'ATENDIDA', 150.00, 1, 2, 2, NOW(6)),
(6, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 15 DAY), '12:00:00'), 'Chequeo general anual',
    'Paciente sano', 'Sin observaciones', 'CANCELADA', 70.00, 1, 2, 1, NOW(6));
