CREATE DATABASE IF NOT EXISTS wagashi_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_general_ci;

USE wagashi_db;

-- Tabla de tipos de productos

CREATE TABLE tipo_producto (
                               id_tipo INT PRIMARY KEY,
                               descripcion VARCHAR(30) NOT NULL UNIQUE
);

-- Tabla de pedidos

CREATE TABLE pedido (
                        codigo VARCHAR(20) PRIMARY KEY,
                        nombre_cliente VARCHAR(80) NOT NULL
);

-- Tabla de productos

CREATE TABLE producto (
                          codigo VARCHAR(7) PRIMARY KEY,
                          id_tipo INT NOT NULL,
                          codigo_pedido VARCHAR(20) NOT NULL,
                          nombre VARCHAR(80) NOT NULL,
                          precio_base DECIMAL(10,2) NOT NULL,
                          estado VARCHAR(30) NOT NULL DEFAULT 'Pendiente',

                          sabor VARCHAR(30) NULL,
                          chantilli BOOLEAN NULL,
                          fruta BOOLEAN NULL,

                          categoria VARCHAR(20) NULL,
                          crema BOOLEAN NULL,

                          FOREIGN KEY (id_tipo)
                              REFERENCES tipo_producto(id_tipo),

                          FOREIGN KEY (codigo_pedido)
                              REFERENCES pedido(codigo),

                          CHECK (precio_base > 0),

                          CHECK (estado IN (
                                            'Pendiente',
                                            'En preparación',
                                            'Entregado'
                              )),

                          CHECK (codigo REGEXP '^PROD[0-9]{3}$'),

    CHECK (sabor IN (
        'Tres leches',
        'Chocolate',
        'Naranja',
        'Milhojas',
        'Vainilla',
        'Frutilla'
    )),

    CHECK (categoria IN ('Dulce', 'Salada'))
);

-- Registros iniciales

INSERT INTO tipo_producto (id_tipo, descripcion)
VALUES
    (1, 'Pastel'),
    (2, 'Waffles');