-- ============================================
-- Système de Réservation de Salles de Réunion
-- Schema SQL pour MySQL
-- ============================================

-- Créer la base de données
CREATE DATABASE IF NOT EXISTS reservation_salles;
USE reservation_salles;

-- ============================================
-- Table: salles
-- ============================================
DROP TABLE IF EXISTS reservations;
DROP TABLE IF EXISTS salles;
DROP TABLE IF EXISTS users;

CREATE TABLE salles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    type VARCHAR(50) NOT NULL,
    capacite INT NOT NULL,
    equipements VARCHAR(255)
);

-- ============================================
-- Table: reservations
-- ============================================
CREATE TABLE reservations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    utilisateur VARCHAR(100) NOT NULL,
    salle_id INT NOT NULL,
    date_reservation DATE NOT NULL,
    heure_debut TIME NOT NULL,
    heure_fin TIME NOT NULL,
    FOREIGN KEY (salle_id) REFERENCES salles(id) ON DELETE CASCADE
);

-- ============================================
-- Table: users
-- ============================================
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'USER'
);

-- ============================================
-- Données de test
-- ============================================

-- Insertion des salles selon les spécifications
-- Salle petite : 4-6 personnes, tableau blanc + projecteur
INSERT INTO salles (type, capacite, equipements) VALUES
('petite', 4, 'Tableau blanc, Projecteur'),
('petite', 6, 'Tableau blanc, Projecteur');

-- Salle moyenne : 6-12 personnes, tableau blanc + projecteur + vidéoconférence
INSERT INTO salles (type, capacite, equipements) VALUES
('moyenne', 8, 'Tableau blanc, Projecteur, Vidéoconférence'),
('moyenne', 10, 'Tableau blanc, Projecteur, Vidéoconférence'),
('moyenne', 12, 'Tableau blanc, Projecteur, Vidéoconférence');

-- Salle grande : 12-25 personnes, tous les équipements + microphones + écran
INSERT INTO salles (type, capacite, equipements) VALUES
('grande', 15, 'Tableau blanc, Projecteur, Vidéoconférence, Microphones, Écran de présentation'),
('grande', 20, 'Tableau blanc, Projecteur, Vidéoconférence, Microphones, Écran de présentation'),
('grande', 25, 'Tableau blanc, Projecteur, Vidéoconférence, Microphones, Écran de présentation');

-- Insertion d'utilisateurs de test
-- Mot de passe: "password" pour tous (à hasher en production)
INSERT INTO users (username, password, role) VALUES
('admin', 'admin123', 'ADMIN'),
('alice', 'password', 'USER'),
('bob', 'password', 'USER'),
('charlie', 'password', 'USER');

-- Insertion de quelques réservations de test
INSERT INTO reservations (utilisateur, salle_id, date_reservation, heure_debut, heure_fin) VALUES
('alice', 1, '2026-01-21', '09:00:00', '10:00:00'),
('bob', 3, '2026-01-21', '14:00:00', '16:00:00'),
('alice', 5, '2026-01-22', '10:00:00', '12:00:00'),
('charlie', 2, '2026-01-22', '15:00:00', '17:00:00');

-- ============================================
-- Index pour améliorer les performances
-- ============================================
CREATE INDEX idx_reservations_date ON reservations(date_reservation);
CREATE INDEX idx_reservations_salle ON reservations(salle_id);
CREATE INDEX idx_reservations_user ON reservations(utilisateur);

-- ============================================
-- Vérification
-- ============================================
SELECT 'Base de données créée avec succès!' AS status;
SELECT COUNT(*) AS nombre_salles FROM salles;
SELECT COUNT(*) AS nombre_users FROM users;
SELECT COUNT(*) AS nombre_reservations FROM reservations;
