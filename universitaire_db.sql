DROP DATABASE IF EXISTS universitaire_db;
CREATE DATABASE universitaire_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE universitaire_db;

-- Ceci est le requette créé par RATODISOA Jeremi Richan Tossy

-- 1) Table etudiant

CREATE TABLE etudiants (
    num_inscription VARCHAR(20) NOT NULL,    -- ex: UA008021FS2026L1
    nom VARCHAR(50) NOT NULL,
    prenom VARCHAR(60) NOT NULL,
    sexe CHAR(1) NOT NULL,
    date_naissance DATE NOT NULL,
    CONSTRAINT pk_etudiants PRIMARY KEY (num_inscription),
    CONSTRAINT ck_etudiants_sexe CHECK (sexe IN ('M', 'F'))
) ENGINE = InnoDB;
