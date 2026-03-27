-- Script de creación de base de datos para S.A.C.S
-- Sistema de Archivo Centro de Servicios

-- Tabla de usuarios del sistema
CREATE TABLE usuarios (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    identificacion VARCHAR(20) NOT NULL UNIQUE,
    nombre_completo VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    contrasena VARCHAR(255) NOT NULL,
    perfil ENUM('ADMINISTRADOR', 'USUARIO', 'ASISTENTE') NOT NULL,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    activo BOOLEAN DEFAULT TRUE
);

-- Tabla de clases de archivo
CREATE TABLE clases_archivo (
    id_clase INT AUTO_INCREMENT PRIMARY KEY,
    codigo_clase VARCHAR(10) NOT NULL UNIQUE,
    descripcion VARCHAR(100) NOT NULL,
    activa BOOLEAN DEFAULT TRUE
);

-- Tabla de anaqueles
CREATE TABLE anaqueles (
    id_anaquel INT AUTO_INCREMENT PRIMARY KEY,
    numero_anaquel INT NOT NULL,
    descripcion VARCHAR(100),
    activo BOOLEAN DEFAULT TRUE
);

-- Tabla principal de procesos archivados
CREATE TABLE procesos_archivados (
    id_proceso INT AUTO_INCREMENT PRIMARY KEY,
    numero_interno VARCHAR(20) NOT NULL UNIQUE,
    nombre_procesado VARCHAR(100) NOT NULL,
    id_clase INT NOT NULL,
    id_anaquel INT NOT NULL,
    estado ENUM('EN_CAJA', 'PRESTADO', 'PERDIDO', 'OTRO') DEFAULT 'EN_CAJA',
    observacion TEXT,
    fecha_archivo DATE,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    usuario_registro INT,
    FOREIGN KEY (id_clase) REFERENCES clases_archivo(id_clase),
    FOREIGN KEY (id_anaquel) REFERENCES anaqueles(id_anaquel),
    FOREIGN KEY (usuario_registro) REFERENCES usuarios(id_usuario)
);

-- Tabla de historial de cambios
CREATE TABLE historial_cambios (
    id_historial INT AUTO_INCREMENT PRIMARY KEY,
    id_proceso INT NOT NULL,
    campo_modificado VARCHAR(50) NOT NULL,
    valor_anterior TEXT,
    valor_nuevo TEXT,
    fecha_cambio TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    usuario_cambio INT,
    FOREIGN KEY (id_proceso) REFERENCES procesos_archivados(id_proceso),
    FOREIGN KEY (usuario_cambio) REFERENCES usuarios(id_usuario)
);

-- Insertar datos iniciales
INSERT INTO clases_archivo (codigo_clase, descripcion) VALUES 
('2008', 'Clase 2008 - Procesos Penales'),
('2009', 'Clase 2009 - Procesos Civiles');

INSERT INTO anaqueles (numero_anaquel, descripcion) VALUES 
(1, 'Anaquel 1 - Sección A'),
(2, 'Anaquel 2 - Sección B');

-- Usuario administrador por defecto
INSERT INTO usuarios (identificacion, nombre_completo, email, contrasena, perfil) VALUES 
('12345678', 'Administrador SACS', 'admin@sacs.gov.co', 'admin123', 'ADMINISTRADOR');

-- Datos de ejemplo
INSERT INTO procesos_archivados (numero_interno, nombre_procesado, id_clase, id_anaquel, estado, observacion, fecha_archivo, usuario_registro) VALUES 
('001', 'Carlos Gómez', 1, 1, 'EN_CAJA', 'Proceso archivado correctamente', '2025-01-15', 1),
('002', 'Lucía Pérez', 1, 2, 'PRESTADO', 'En préstamo a fiscalía', '2025-02-10', 1),
('003', 'Juan Rodríguez', 2, 1, 'EN_CAJA', 'Proceso civil archivado', '2025-03-05', 1);
