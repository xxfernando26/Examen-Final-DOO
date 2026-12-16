CREATE DATABASE doctor_tecno;
USE doctor_tecno;

-- Tabla para los tipos de equipo (Notebook o Celular)
CREATE TABLE tipo_equipo (
    id INT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL
);
-- Tabla para guardar los datos de los clientes
CREATE TABLE cliente (
    id INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(15) NOT NULL
);
-- Tabla principal con los datos generales de la orden de reparación
CREATE TABLE orden_reparacion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tipo_id INT NOT NULL,
    cliente_id INT NOT NULL,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    numero_serie VARCHAR(50) NOT NULL,
    marca VARCHAR(50) NOT NULL,
    modelo VARCHAR(50) NOT NULL,
    falla VARCHAR(200) NOT NULL,
    costo_repuestos DOUBLE NOT NULL,
    FOREIGN KEY (tipo_id)
        REFERENCES tipo_equipo(id),
    FOREIGN KEY (cliente_id)
        REFERENCES cliente(id)
);
-- Tabla con los datos propios de los notebooks
CREATE TABLE notebook (
    orden_id INT PRIMARY KEY,
    incluye_cargador BOOLEAN NOT NULL,
    ram_gb INT NOT NULL,
    FOREIGN KEY (orden_id)
        REFERENCES orden_reparacion(id)
);
-- Tabla con los datos propios de los celulares
CREATE TABLE celular (
    orden_id INT PRIMARY KEY,
    imei VARCHAR(15) NOT NULL,
    solo_software BOOLEAN NOT NULL,
    FOREIGN KEY (orden_id)
        REFERENCES orden_reparacion(id)
);

-- Insertar tipos de equipo base (catálogo necesario para las llaves foráneas)
    INSERT INTO tipo_equipo VALUES (1, 'Notebook');
    INSERT INTO tipo_equipo VALUES (2, 'Celular');