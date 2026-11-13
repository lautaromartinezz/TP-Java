CREATE DATABASE IF NOT EXISTS javaDB;
USE javaDB;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS resultado;
DROP TABLE IF EXISTS puerta_asignada;
DROP TABLE IF EXISTS puesto_asignado;
DROP TABLE IF EXISTS nino_miedo;
DROP TABLE IF EXISTS nino;
DROP TABLE IF EXISTS puerta;
DROP TABLE IF EXISTS puesto;
DROP TABLE IF EXISTS monster_miedo;
DROP TABLE IF EXISTS miedo;
DROP TABLE IF EXISTS usuario;
DROP TABLE IF EXISTS rol;
DROP TABLE IF EXISTS monster;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE monster (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    legajo INT NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE rol (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(20) NOT NULL UNIQUE,
    descripcion VARCHAR(255),
    legajo_desde INT NOT NULL,
    legajo_hasta INT NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    id_rol INT NOT NULL,
    id_monster INT NOT NULL,
    CONSTRAINT fk_usuario_rol FOREIGN KEY (id_rol) REFERENCES rol(id),
    CONSTRAINT fk_usuario_monster FOREIGN KEY (id_monster) REFERENCES monster(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE miedo (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE monster_miedo (
    id_monster INT NOT NULL,
    id_miedo INT NOT NULL,
    PRIMARY KEY (id_monster, id_miedo),
    CONSTRAINT fk_monster_miedo_monster FOREIGN KEY (id_monster) REFERENCES monster(id) ON DELETE CASCADE,
    CONSTRAINT fk_monster_miedo_miedo FOREIGN KEY (id_miedo) REFERENCES miedo(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE puesto (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    descripcion VARCHAR(255),
    ubicacion VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE puerta (
    id INT AUTO_INCREMENT PRIMARY KEY,
    numero VARCHAR(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE nino (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    id_puerta INT NOT NULL UNIQUE,
    CONSTRAINT fk_nino_puerta FOREIGN KEY (id_puerta) REFERENCES puerta(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE nino_miedo (
    id_nino INT NOT NULL,
    id_miedo INT NOT NULL,
    PRIMARY KEY (id_nino, id_miedo),
    CONSTRAINT fk_nino_miedo_nino FOREIGN KEY (id_nino) REFERENCES nino(id) ON DELETE CASCADE,
    CONSTRAINT fk_nino_miedo_miedo FOREIGN KEY (id_miedo) REFERENCES miedo(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE puesto_asignado (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_puesto INT NOT NULL,
    id_monster INT NOT NULL,
    fecha DATE NOT NULL,
    CONSTRAINT fk_puesto_asignado_puesto FOREIGN KEY (id_puesto) REFERENCES puesto(id),
    CONSTRAINT fk_puesto_asignado_monster FOREIGN KEY (id_monster) REFERENCES monster(id),
    CONSTRAINT uq_puesto_asignado_puesto_fecha UNIQUE (id_puesto, fecha),
    CONSTRAINT uq_puesto_asignado_monster_fecha UNIQUE (id_monster, fecha)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE puerta_asignada (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_puesto_asignado INT NOT NULL,
    id_puerta INT NOT NULL,
    CONSTRAINT fk_puerta_asignada_puesto_asignado FOREIGN KEY (id_puesto_asignado) REFERENCES puesto_asignado(id),
    CONSTRAINT fk_puerta_asignada_puerta FOREIGN KEY (id_puerta) REFERENCES puerta(id),
    CONSTRAINT uq_puerta_asignada UNIQUE (id_puesto_asignado, id_puerta)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE resultado (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_puerta_asignada INT NOT NULL UNIQUE,
    fecha DATETIME NOT NULL,
    energia_generada INT NOT NULL,
    CONSTRAINT fk_resultado_puerta_asignada FOREIGN KEY (id_puerta_asignada) REFERENCES puerta_asignada(id),
    CONSTRAINT ck_resultado_energia CHECK (energia_generada BETWEEN 0 AND 1000)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
