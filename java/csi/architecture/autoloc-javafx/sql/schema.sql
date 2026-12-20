-- ============================================================================
-- Étape 1.1 : Script de création de la base de données (3 tables)
-- Projet    : Gestion de Location de Voitures (Agence Locale)
-- SGBD      : MySQL 8+
-- ============================================================================

CREATE DATABASE IF NOT EXISTS autoloc_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE autoloc_db;

-- 1. Table VEHICULE
CREATE TABLE IF NOT EXISTS vehicule (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    immatriculation VARCHAR(20)    NOT NULL UNIQUE,
    marque          VARCHAR(50)    NOT NULL,
    modele          VARCHAR(50)    NOT NULL,
    annee           INT            NOT NULL,
    categorie       VARCHAR(30)    NOT NULL,
    carburant       VARCHAR(20)    NOT NULL,
    prix_par_jour   DECIMAL(10, 2) NOT NULL CHECK (prix_par_jour > 0),
    statut          VARCHAR(20)    NOT NULL DEFAULT 'DISPONIBLE'
                    CHECK (statut IN ('DISPONIBLE', 'LOUE'))
);

-- 2. Table CLIENT
CREATE TABLE IF NOT EXISTS client (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    cin              VARCHAR(20)  NOT NULL UNIQUE,
    nom              VARCHAR(60)  NOT NULL,
    prenom           VARCHAR(60)  NOT NULL,
    telephone        VARCHAR(20)  NOT NULL,
    email            VARCHAR(100) NULL,
    numero_permis    VARCHAR(30)  NOT NULL UNIQUE,
    date_inscription DATE         NOT NULL
);

-- 3. Table LOCATION
CREATE TABLE IF NOT EXISTS location (
    id                     BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicule_id            BIGINT         NOT NULL,
    client_id              BIGINT         NOT NULL,
    date_debut             DATE           NOT NULL,
    date_fin               DATE           NOT NULL,
    date_cloture_reelle    DATE           NULL,
    nombre_jours           INT            NOT NULL CHECK (nombre_jours >= 1),
    prix_par_jour_applique DECIMAL(10, 2) NOT NULL,
    taux_remise            DECIMAL(5, 2)  NOT NULL DEFAULT 0.00,
    montant_brut           DECIMAL(10, 2) NOT NULL,
    montant_remise         DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    montant_total          DECIMAL(10, 2) NOT NULL,
    statut                 VARCHAR(20)    NOT NULL DEFAULT 'EN_COURS'
                           CHECK (statut IN ('EN_COURS', 'CLOTUREE')),
    CONSTRAINT fk_location_vehicule FOREIGN KEY (vehicule_id)
        REFERENCES vehicule(id) ON DELETE RESTRICT,
    CONSTRAINT fk_location_client FOREIGN KEY (client_id)
        REFERENCES client(id) ON DELETE RESTRICT,
    CONSTRAINT chk_location_dates CHECK (date_fin > date_debut)
);

-- Jeu de données initial pour démonstration
INSERT INTO vehicule (immatriculation, marque, modele, annee, categorie, carburant, prix_par_jour, statut) VALUES
('12345-A-26', 'Dacia', 'Logan', 2024, 'Berline', 'Diesel', 300.00, 'DISPONIBLE'),
('67890-B-26', 'Renault', 'Clio 5', 2024, 'Citadine', 'Essence', 350.00, 'DISPONIBLE'),
('11223-D-26', 'Peugeot', '2008', 2025, 'SUV', 'Diesel', 500.00, 'DISPONIBLE'),
('44556-E-26', 'Volkswagen', 'Golf 8', 2024, 'Berline', 'Diesel', 600.00, 'DISPONIBLE');

INSERT INTO client (cin, nom, prenom, telephone, email, numero_permis, date_inscription) VALUES
('AB123456', 'Alami', 'Youssef', '0661223344', 'y.alami@email.ma', 'P-2019-88412', CURDATE()),
('BK789012', 'Idrissi', 'Sara', '0662457890', 'sara.idrissi@email.ma', 'P-2020-34109', CURDATE());
