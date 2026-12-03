CREATE DATABASE IF NOT EXISTS locadora CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE locadora;

CREATE TABLE IF NOT EXISTS veiculo (
    placa VARCHAR(7) PRIMARY KEY,
    modelo VARCHAR(100) NOT NULL,
    ano INT NOT NULL,
    diaria DECIMAL(10,2) NOT NULL,
    disponivel BOOLEAN NOT NULL DEFAULT TRUE,
    tipo VARCHAR(10) NOT NULL,
    portas INT,
    cambio VARCHAR(12),
    cilindradas INT,
    partida_eletrica BOOLEAN,
    CONSTRAINT ck_ano CHECK (ano >= 1900),
    CONSTRAINT ck_diaria CHECK (diaria > 0),
    CONSTRAINT ck_tipo CHECK (
        (tipo = 'CARRO' AND portas IS NOT NULL AND portas BETWEEN 2 AND 5
         AND cambio IS NOT NULL AND cambio IN ('MANUAL','AUTOMATICO')
         AND cilindradas IS NULL AND partida_eletrica IS NULL)
        OR
        (tipo = 'MOTO' AND cilindradas IS NOT NULL AND cilindradas BETWEEN 1 AND 10000
         AND partida_eletrica IS NOT NULL AND partida_eletrica IN (0,1)
         AND portas IS NULL AND cambio IS NULL)
    )
);
