CREATE DATABASE IF NOT EXISTS bytefix;
USE bytefix;

DROP TABLE IF EXISTS ticket;
DROP TABLE IF EXISTS cliente;

CREATE TABLE cliente (
    id INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(12) NOT NULL UNIQUE,
    nombre_completo VARCHAR(120) NOT NULL,
    correo VARCHAR(120) NOT NULL
);

CREATE TABLE ticket (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(10) NOT NULL UNIQUE,
    tipo VARCHAR(20) NOT NULL,
    marca VARCHAR(60) NOT NULL,
    modelo VARCHAR(80) NOT NULL,
    falla_reportada VARCHAR(255) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    cliente_id INT NOT NULL,
    memoria_ram INT NULL,
    respaldo_datos BOOLEAN NULL,
    almacenamiento_gb INT NULL,
    estado_pantalla VARCHAR(20) NULL,
    CONSTRAINT fk_ticket_cliente FOREIGN KEY (cliente_id) REFERENCES cliente(id)
);

-- 3 clientes ficticios iniciales (RUTs con dígito verificador real)
INSERT INTO cliente (rut, nombre_completo, correo) VALUES
('18245671-3', 'Joao Gaete Caneo', 'Jo.Gaete@duocuc.cl'),
('20456789-1', 'Juaquin Orellana Monje', 'Ju.OrellMon@duocuc.cl'),
('17654321-3', 'Franco Escamilla Lopez', 'Fran.Escamilla@duocuc.cl');

-- Tickets iniciales cubriendo los 4 tipos y distintos estados
INSERT INTO ticket (codigo, tipo, marca, modelo, falla_reportada, estado, cliente_id, memoria_ram, respaldo_datos, almacenamiento_gb, estado_pantalla) VALUES
('NT-100101', 'Notebook', 'Lenovo', 'IdeaPad 5', 'No carga la batería y se calienta', 'EN_DIAGNOSTICO', 1, 16, TRUE, NULL, NULL),
('SM-200202', 'Smartphone', 'Samsung', 'Galaxy S23', 'Caída con golpe en esquina superior', 'INGRESADO', 1, NULL, NULL, 256, 'TRIZADA'),
('PC-300303', 'Computador', 'HP', 'Pavilion Desktop', 'Se reinicia al abrir programas pesados', 'PRUEBAS_FINALES', 2, 32, FALSE, NULL, NULL),
('TB-400404', 'Tablet', 'Apple', 'iPad Air', 'Puerto de carga suelto', 'ENTREGADO', 3, NULL, NULL, 128, 'INTACTA');