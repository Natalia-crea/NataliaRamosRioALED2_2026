-- Script de creacion de la base de datos "club_deportivo_canchas"
-- Opcion A: Reserva (entidad principal) + Cancha (segunda entidad, con estado de mantenimiento)

DROP DATABASE IF EXISTS club_deportivo_canchas;
CREATE DATABASE club_deportivo_canchas;
USE club_deportivo_canchas;

-- Tabla de canchas (sprint extra - segunda entidad)
CREATE TABLE canchas (
    idcancha INT NOT NULL AUTO_INCREMENT,
    tipo     VARCHAR(30) NOT NULL,
    nombre   VARCHAR(30) NOT NULL,
    precio   NUMERIC(8,2) NOT NULL,                  -- precio por hora
    estado   VARCHAR(20) NOT NULL DEFAULT 'Disponible', -- 'Disponible' o 'En mantenimiento'
    PRIMARY KEY (idcancha)
);

INSERT INTO canchas (tipo, nombre, precio, estado) VALUES
('Futbol 5',  'Cancha 1',         3500, 'Disponible'),
('Futbol 5',  'Cancha 2',         3500, 'Disponible'),
('Futbol 7',  'Cancha A',         4800, 'Disponible'),
('Futbol 7',  'Cancha B',         4800, 'Disponible'),
('Futbol 11', 'Cancha Principal', 7000, 'Disponible'),
('Tenis',     'Cancha Tenis 1',   2500, 'Disponible'),
('Tenis',     'Cancha Tenis 2',   2500, 'En mantenimiento'),
('Padel',     'Cancha Padel 1',   3000, 'Disponible'),
('Padel',     'Cancha Padel 2',   3000, 'Disponible'),
('Basquet',   'Cancha Basquet 1', 4000, 'Disponible'),
('Basquet',   'Cancha Basquet 2', 4000, 'Disponible'),
('Rugby',     'Cancha Rugby',     6500, 'Disponible');

-- Tabla de reservas (cada reserva pertenece a una cancha)
CREATE TABLE reservas (
    idreserva INT NOT NULL AUTO_INCREMENT,
    idcancha  INT NOT NULL,
    cliente   VARCHAR(30) NOT NULL,
    fecha     VARCHAR(10) NOT NULL,  -- formato dd/mm/aaaa
    hora      VARCHAR(5)  NOT NULL,  -- formato HH:mm
    PRIMARY KEY (idreserva),
    FOREIGN KEY (idcancha) REFERENCES canchas(idcancha)
);

INSERT INTO reservas (idcancha, cliente, fecha, hora) VALUES
(1,  'Raul Gomez',      '15/10/2026', '18:00'),
(6,  'Natalia Lopez',   '16/10/2026', '09:00'),
(8,  'Martin Diaz',     '16/10/2026', '20:00'),
(12, 'Sofia Fernandez', '18/10/2026', '15:00');
