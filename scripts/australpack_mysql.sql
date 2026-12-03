DROP DATABASE IF EXISTS australpack;
CREATE DATABASE australpack CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE australpack;

CREATE TABLE remitente (
    rut VARCHAR(12) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono CHAR(9) NOT NULL,
    CONSTRAINT pk_remitente PRIMARY KEY (rut)
) ENGINE=InnoDB;

CREATE TABLE tipo_envio (
    id_tipo INT NOT NULL,
    descripcion VARCHAR(30) NOT NULL,
    CONSTRAINT pk_tipo_envio PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_envio_descripcion UNIQUE (descripcion)
) ENGINE=InnoDB;

CREATE TABLE estado_envio (
    id_estado INT NOT NULL,
    descripcion VARCHAR(25) NOT NULL,
    orden INT NOT NULL,
    CONSTRAINT pk_estado_envio PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_envio_descripcion UNIQUE (descripcion),
    CONSTRAINT uq_estado_envio_orden UNIQUE (orden)
) ENGINE=InnoDB;

CREATE TABLE envio (
    id INT NOT NULL AUTO_INCREMENT,
    codigo_envio VARCHAR(10) NOT NULL,
    id_tipo INT NOT NULL,
    id_estado INT NOT NULL,
    remitente_rut VARCHAR(12) NOT NULL,
    destinatario VARCHAR(100) NOT NULL,
    destino_ciudad VARCHAR(80) NOT NULL,
    peso_kg DECIMAL(6,2) NOT NULL,
    CONSTRAINT pk_envio PRIMARY KEY (id),
    CONSTRAINT uq_envio_codigo UNIQUE (codigo_envio),
    CONSTRAINT fk_envio_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_envio (id_tipo),
    CONSTRAINT fk_envio_estado FOREIGN KEY (id_estado) REFERENCES estado_envio (id_estado),
    CONSTRAINT fk_envio_remitente FOREIGN KEY (remitente_rut) REFERENCES remitente (rut),
    CONSTRAINT ck_envio_peso CHECK (peso_kg BETWEEN 0.10 AND 500.00)
) ENGINE=InnoDB;

CREATE TABLE paquete_estandar (
    envio_id INT NOT NULL,
    tipo_embalaje VARCHAR(30) NOT NULL,
    CONSTRAINT pk_paquete_estandar PRIMARY KEY (envio_id),
    CONSTRAINT fk_paquete_estandar_envio FOREIGN KEY (envio_id) REFERENCES envio (id) ON DELETE CASCADE,
    CONSTRAINT ck_paquete_estandar_embalaje CHECK (tipo_embalaje IN ('Sobre liviano', 'Caja estándar', 'Embalaje frágil'))
) ENGINE=InnoDB;

CREATE TABLE carga_refrigerada (
    envio_id INT NOT NULL,
    temperatura_c INT NOT NULL,
    CONSTRAINT pk_carga_refrigerada PRIMARY KEY (envio_id),
    CONSTRAINT fk_carga_refrigerada_envio FOREIGN KEY (envio_id) REFERENCES envio (id) ON DELETE CASCADE,
    CONSTRAINT ck_carga_refrigerada_temperatura CHECK (temperatura_c BETWEEN -25 AND 10)
) ENGINE=InnoDB;

CREATE TABLE carga_paletizada (
    envio_id INT NOT NULL,
    cantidad_pallets INT NOT NULL,
    CONSTRAINT pk_carga_paletizada PRIMARY KEY (envio_id),
    CONSTRAINT fk_carga_paletizada_envio FOREIGN KEY (envio_id) REFERENCES envio (id) ON DELETE CASCADE,
    CONSTRAINT ck_carga_paletizada_pallets CHECK (cantidad_pallets BETWEEN 1 AND 10)
) ENGINE=InnoDB;

INSERT INTO tipo_envio (id_tipo, descripcion) VALUES
(1, 'Paquete Estándar'),
(2, 'Carga Refrigerada'),
(3, 'Carga Paletizada');

INSERT INTO estado_envio (id_estado, descripcion, orden) VALUES
(1, 'Recepcionado', 1),
(2, 'En tránsito', 2),
(3, 'En reparto', 3),
(4, 'Entregado', 4);

INSERT INTO remitente (rut, nombre_completo, telefono) VALUES
('15.432.876-4', 'Camila Fuentes Rojas', '987654321'),
('18.294.510-K', 'Rodrigo Valenzuela Muñoz', '976543210'),
('12.845.190-2', 'Valentina Soto Herrera', '965432109');

INSERT INTO envio (id, codigo_envio, id_tipo, id_estado, remitente_rut, destinatario, destino_ciudad, peso_kg) VALUES
(1, 'EST-1001', 1, 1, '15.432.876-4', 'Matías Contreras Díaz', 'Puerto Montt', 4.50),
(2, 'EST-1002', 1, 4, '12.845.190-2', 'Javiera Navarro Pino', 'Valdivia', 1.20),
(3, 'REF-2001', 2, 2, '18.294.510-K', 'Pesquera Austral Ltda.', 'Punta Arenas', 85.00),
(4, 'PAL-3001', 3, 3, '15.432.876-4', 'Bodegas Patagonia S.A.', 'Coyhaique', 320.50);

INSERT INTO paquete_estandar (envio_id, tipo_embalaje) VALUES
(1, 'Embalaje frágil'),
(2, 'Sobre liviano');

INSERT INTO carga_refrigerada (envio_id, temperatura_c) VALUES
(3, -18);

INSERT INTO carga_paletizada (envio_id, cantidad_pallets) VALUES
(4, 4);
