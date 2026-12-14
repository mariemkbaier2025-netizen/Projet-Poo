CREATE DATABASE IF NOT EXISTS ecopulse_db CHARACTER SET utf8mb4;
USE ecopulse_db;

CREATE TABLE IF NOT EXISTS equipements (
    id VARCHAR(30) PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    quartier VARCHAR(100) NOT NULL,
    type_equipement VARCHAR(50) NOT NULL,
    actif BOOLEAN DEFAULT TRUE,
    valeur_principale DOUBLE DEFAULT 0.0,
    capacite_max DOUBLE DEFAULT 0.0
);

DROP TABLE IF EXISTS citoyens;
CREATE TABLE citoyens (
    id_citoyen VARCHAR(30) PRIMARY KEY,
    nom_complet VARCHAR(100) NOT NULL,
    email VARCHAR(120) UNIQUE NOT NULL,
    solde_ecopoints INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS alertes_urbaines (
    id INT AUTO_INCREMENT PRIMARY KEY,
    type_crise VARCHAR(50) NOT NULL,
    message TEXT NOT NULL,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);