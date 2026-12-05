-- Base de datos del Parchis en red.
-- Correr este script UNA vez en MySQL Workbench (en la computadora donde corre ServidorSala).

CREATE DATABASE IF NOT EXISTS parchis;
USE parchis;

-- Perfil del jugador (lo que captura en "Crea tu perfil de juego").
CREATE TABLE IF NOT EXISTS perfiles (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(15) NOT NULL UNIQUE,
    avatar          VARCHAR(20) NOT NULL,
    color           VARCHAR(10) NOT NULL,
    fecha_registro  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Estadisticas acumuladas de cada jugador (CU-05). Se actualizan al terminar cada partida.
CREATE TABLE IF NOT EXISTS estadisticas (
    id                    INT AUTO_INCREMENT PRIMARY KEY,
    nombre                VARCHAR(15) NOT NULL UNIQUE,
    partidas_jugadas      INT NOT NULL DEFAULT 0,
    partidas_ganadas      INT NOT NULL DEFAULT 0,
    partidas_abandonadas  INT NOT NULL DEFAULT 0,
    fichas_comidas        INT NOT NULL DEFAULT 0,
    FOREIGN KEY (nombre) REFERENCES perfiles(nombre)
);

-- Cada partida que se termino (CU-05).
CREATE TABLE IF NOT EXISTS partidas (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    ganador           VARCHAR(15) NOT NULL,
    numero_jugadores  INT NOT NULL,
    fecha             DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Para revisar que se guardaron (evidencia para las pruebas):
-- SELECT * FROM perfiles;
-- SELECT * FROM estadisticas;
-- SELECT * FROM partidas;
