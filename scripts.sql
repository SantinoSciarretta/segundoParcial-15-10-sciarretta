DROP DATABASE IF EXISTS logistica;
CREATE DATABASE logistica;
USE logistica;

CREATE TABLE usuario (
                         id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
                         username VARCHAR(80) NOT NULL UNIQUE,
                         pass   VARCHAR(255) NOT NULL,
                         rol ENUM('ADMIN','CHOFER') NOT NULL
);

CREATE TABLE categoria (
                           id TINYINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
                           codigo VARCHAR(10) NOT NULL UNIQUE,
                           toneladas_hasta DECIMAL(6,2) NOT NULL
);

CREATE TABLE chofer (
                        id_usuario INT UNSIGNED PRIMARY KEY,
                        dni VARCHAR(20) NOT NULL UNIQUE,
                        nombre VARCHAR(80) NOT NULL,
                        apellido VARCHAR(80) NOT NULL,
                        telefono VARCHAR(30),
                        categoria_id TINYINT UNSIGNED NOT NULL,
                        FOREIGN KEY (id_usuario) REFERENCES usuario(id)
                            ON DELETE CASCADE ON UPDATE CASCADE,
                        FOREIGN KEY (categoria_id) REFERENCES categoria(id)
                            ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE camion (
                        id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
                        dominio VARCHAR(15) NOT NULL UNIQUE,
                        marca VARCHAR(60),
                        modelo VARCHAR(60),
                        toneladas_max DECIMAL(6,2) NOT NULL,
                        tanque_litros DECIMAL(8,2) NOT NULL,
                        consumo_litros_x_km DECIMAL(10,6) NOT NULL,
                        estado ENUM('DISPONIBLE','MANTENIMIENTO') NOT NULL DEFAULT 'DISPONIBLE'
);

CREATE TABLE ciudad (
                        id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
                        nombre VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE recorrido (
                           id          INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
                           id_origen   INT UNSIGNED NOT NULL,
                           id_destino  INT UNSIGNED NOT NULL,
                           km          INT NOT NULL,
                           CONSTRAINT fk_rec_origen   FOREIGN KEY (id_origen)  REFERENCES ciudad(id)
                               ON DELETE RESTRICT ON UPDATE CASCADE,
                           CONSTRAINT fk_rec_destino  FOREIGN KEY (id_destino) REFERENCES ciudad(id)
                               ON DELETE RESTRICT ON UPDATE CASCADE,
                           CONSTRAINT uq_recorrido UNIQUE (id_origen, id_destino)
);

CREATE TABLE viaje (
                       id                INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
                       id_chofer         INT UNSIGNED NOT NULL,
                       id_camion        INT UNSIGNED NOT NULL,
                       id_recorrido        INT UNSIGNED NOT NULL,
                       estado ENUM('PENDIENTE','EN_CURSO','FINALIZADO','CANCELADO') NOT NULL DEFAULT 'PENDIENTE',
                       fecha_asignacion  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       fecha_inicio      DATETIME NULL,
                       fecha_fin         DATETIME NULL,
                       km_estimados INT UNSIGNED,
                       dias_estimados    INT NOT NULL,
                       tanques_estimados INT NOT NULL,
                       CONSTRAINT fk_viaje_chofer   FOREIGN KEY (id_chofer )  REFERENCES chofer(id_usuario) ON DELETE RESTRICT ON UPDATE CASCADE,
                       CONSTRAINT fk_viaje_camion   FOREIGN KEY (id_camion)  REFERENCES camion(id) ON DELETE RESTRICT ON UPDATE CASCADE,
                       CONSTRAINT fk_viaje_recorrido  FOREIGN KEY (id_recorrido) REFERENCES recorrido(id) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- Inserts para poblar la base de datos

START TRANSACTION;


-- 1) Categorías (en toneladas)

INSERT INTO categoria (codigo, toneladas_hasta) VALUES
                                                    ('C1', 7.50),   -- hasta 7.500 kg
                                                    ('C2', 12.00),  -- >3.500 y hasta 12.000 kg
                                                    ('C3', 24.00);  -- >12.000 y hasta 24.000 kg


-- 2) Ciudades (IDs fijos)

INSERT INTO ciudad (id, nombre) VALUES
                                    (1, 'Cdad. Auto. de Bs.As.'),
                                    (2, 'Córdoba'),
                                    (3, 'Corrientes'),
                                    (4, 'Formosa'),
                                    (5, 'La Plata'),
                                    (6, 'La Rioja'),
                                    (7, 'Mendoza'),
                                    (8, 'Neuquén');


-- 3) Recorridos (ambos sentidos)

-- BA (1) con resto
INSERT INTO recorrido (id_origen, id_destino, km) VALUES
                                                      (1,2,646),(2,1,646),
                                                      (1,3,792),(3,1,792),
                                                      (1,4,933),(4,1,933),
                                                      (1,5,53 ),(5,1,53 ),
                                                      (1,6,985),(6,1,985),
                                                      (1,7,985),(7,1,985),
                                                      (1,8,989),(8,1,989);

-- Córdoba (2) con resto
INSERT INTO recorrido (id_origen, id_destino, km) VALUES
                                                      (2,3,677),(3,2,677),
                                                      (2,4,824),(4,2,824),
                                                      (2,5,698),(5,2,698),
                                                      (2,6,340),(6,2,340),
                                                      (2,7,465),(7,2,465),
                                                      (2,8,907),(8,2,907);

-- Corrientes (3) con resto
INSERT INTO recorrido (id_origen, id_destino, km) VALUES
                                                      (3,4,157),(4,3,157),
                                                      (3,5,830),(5,3,830),
                                                      (3,6,814),(6,3,814),
                                                      (3,7,1113),(7,3,1113),
                                                      (3,8,1534),(8,3,1534);

-- Formosa (4) con resto
INSERT INTO recorrido (id_origen, id_destino, km) VALUES
                                                      (4,5,968),(5,4,968),
                                                      (4,6,927),(6,4,927),
                                                      (4,7,1269),(7,4,1269),
                                                      (4,8,1690),(8,4,1690);

-- La Plata (5) con resto
INSERT INTO recorrido (id_origen, id_destino, km) VALUES
                                                      (5,6,1038),(6,5,1038),
                                                      (5,7,1029),(7,5,1029),
                                                      (5,8,1005),(8,5,1005);

-- La Rioja (6) con resto
INSERT INTO recorrido (id_origen, id_destino, km) VALUES
                                                      (6,7,427),(7,6,427),
                                                      (6,8,1063),(8,6,1063);

-- Mendoza (7) – Neuquén (8)
INSERT INTO recorrido (id_origen, id_destino, km) VALUES
                                                      (7,8,676),(8,7,676);

COMMIT;

-- Admin
INSERT INTO usuario (username, pass, rol) VALUES ('admin','admin','ADMIN');

-- Stored Procedure para Callable Statement

DELIMITER //

CREATE PROCEDURE sp_viaje_listar()
BEGIN
SELECT
    v.id AS viaje_id,
    v.estado AS viaje_estado,
    v.fecha_asignacion,
    v.fecha_inicio,
    v.fecha_fin,
    v.dias_estimados,
    v.tanques_estimados,
    v.km_estimados,
    ch.id_usuario AS chofer_id,
    ch.dni AS chofer_dni,
    ch.nombre AS chofer_nombre,
    ch.apellido AS chofer_apellido,
    ca.id AS camion_id,
    ca.dominio AS camion_dominio,
    ca.marca AS camion_marca,
    ca.modelo AS camion_modelo,
    ca.toneladas_max AS camion_toneladas_max,
    ca.tanque_litros AS camion_tanque_litros,
    ca.consumo_litros_x_km AS camion_consumo_x_km,
    ca.estado AS camion_estado,
    r.id AS recorrido_id,
    r.km AS recorrido_km,
    ori.id AS origen_id,
    ori.nombre AS origen_nombre,
    des.id AS destino_id,
    des.nombre AS destino_nombre

FROM viaje v
         JOIN chofer ch   ON v.id_chofer   = ch.id_usuario
         JOIN camion ca   ON v.id_camion   = ca.id
         JOIN recorrido r ON v.id_recorrido= r.id
         JOIN ciudad ori  ON r.id_origen   = ori.id
         JOIN ciudad des  ON r.id_destino  = des.id;
END //

DELIMITER ;

    -- Buscar viajes realizados por cierto Chofer
CREATE PROCEDURE sp_viaje_por_chofer(IN p_id_chofer INT)
BEGIN
SELECT v.id AS viaje_id, v.estado AS viaje_estado,
       v.fecha_asignacion, v.fecha_inicio, v.fecha_fin,
       v.dias_estimados, v.tanques_estimados, v.km_estimados,
       ch.id_usuario AS chofer_id, ch.dni AS chofer_dni, ch.nombre AS chofer_nombre, ch.apellido AS chofer_apellido,
       ca.id AS camion_id, ca.dominio AS camion_dominio, ca.marca AS camion_marca, ca.modelo AS camion_modelo,
       r.id AS recorrido_id, r.km AS recorrido_km,
       ori.id AS origen_id, ori.nombre AS origen_nombre,
       des.id AS destino_id, des.nombre AS destino_nombre
FROM viaje v
         JOIN chofer ch   ON v.id_chofer = ch.id_usuario
         JOIN camion ca   ON v.id_camion = ca.id
         JOIN recorrido r ON v.id_recorrido = r.id
         JOIN ciudad ori  ON r.id_origen = ori.id
         JOIN ciudad des  ON r.id_destino = des.id
WHERE v.id_chofer = p_id_chofer;
END ;

