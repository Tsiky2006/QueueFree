
BEGIN;

SET TIME ZONE 'Indian/Antananarivo';

-- Extension pour hacher les mots de passe
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- =====================================================
-- 1. ROLES
-- =====================================================

INSERT INTO role (nom) VALUES
('CLIENT'),
('MANAGER'),
('RESPONSABLE');

-- =====================================================
-- 2. CATEGORIES
-- =====================================================

INSERT INTO categorie (nom, description, icone)
VALUES
('Banque', 'Services bancaires', 'bank'),
('Hopital', 'Services hospitaliers', 'hospital'),
('Administration', 'Services administratifs', 'building'),
('Dentiste', 'Services dentaires', 'tooth');

-- =====================================================
-- 3. LIEUX
-- =====================================================

INSERT INTO lieu (ville, quartier)
VALUES
('Antananarivo', 'Analakely'),
('Antananarivo', 'Anosy'),
('Antananarivo', 'Ivato'),
('Antananarivo', 'Ankorondrano'),
('Antananarivo', 'Behoririka'),
('Antsirabe', 'Centre-ville'),
('Toamasina', 'Centre-ville'),
('Mahajanga', 'Centre-ville');

-- =====================================================
-- 4. ETABLISSEMENTS
-- =====================================================

INSERT INTO etablissement (
    nom,
    description,
    adresse,
    id_categorie,
    id_lieu,
    heure_ouverture,
    heure_fermeture
)
VALUES
(
    'BNI Analakely',
    'Agence bancaire de demonstration',
    'Analakely',
    1, 1,
    '08:00', '16:00'
),
(
    'BOA Analakely',
    'Agence bancaire de demonstration',
    'Analakely',
    1, 1,
    '08:00', '16:00'
),
(
    'Hopital Horizon',
    'Hopital de demonstration',
    'Anosy',
    2, 2,
    '07:00', '17:00'
),
(
    'Cabinet Sourire',
    'Cabinet dentaire de demonstration',
    'Ivato',
    4, 3,
    '08:00', '17:00'
),
(
    'Centre administratif',
    'Services administratifs',
    'Analakely',
    3, 1,
    '08:00', '16:00'
);

-- =====================================================
-- 5. UTILISATEURS
-- =====================================================
-- Mot de passe de demonstration : Demo1234!
-- Ne pas utiliser ce mot de passe en production.

INSERT INTO utilisateur (
    nom,
    prenom,
    email,
    mot_de_passe,
    id_role,
    id_etablissement
)
VALUES

-- Clients

('RAKOTO', 'Jean',
 'client1@example.com',
 crypt('Demo1234!', gen_salt('bf')),
 1, NULL),

('RASOA', 'Marie',
 'client2@example.com',
 crypt('Demo1234!', gen_salt('bf')),
 1, NULL),

('RABE', 'Paul',
 'client3@example.com',
 crypt('Demo1234!', gen_salt('bf')),
 1, NULL),

('RANAIVO', 'Sarah',
 'client4@example.com',
 crypt('Demo1234!', gen_salt('bf')),
 1, NULL),

('RAKOTO', 'Lucas',
 'client5@example.com',
 crypt('Demo1234!', gen_salt('bf')),
 1, NULL),

-- Managers

('Manager', 'BNI',
 'manager.bni@example.com',
 crypt('Demo1234!', gen_salt('bf')),
 2, 1),

('Manager', 'Hopital',
 'manager.hopital@example.com',
 crypt('Demo1234!', gen_salt('bf')),
 2, 3),

('Manager', 'Dentiste',
 'manager.dentiste@example.com',
 crypt('Demo1234!', gen_salt('bf')),
 2, 4),

-- Responsables

('Responsable', 'BNI',
 'responsable.bni@example.com',
 crypt('Demo1234!', gen_salt('bf')),
 3, 1),

('Responsable', 'Consultation',
 'responsable.consultation@example.com',
 crypt('Demo1234!', gen_salt('bf')),
 3, 3),

('Responsable', 'Dentaire',
 'responsable.dentaire@example.com',
 crypt('Demo1234!', gen_salt('bf')),
 3, 3),

('Responsable', 'Laboratoire',
 'responsable.laboratoire@example.com',
 crypt('Demo1234!', gen_salt('bf')),
 3, 3),

('Responsable', 'Cabinet',
 'responsable.cabinet@example.com',
 crypt('Demo1234!', gen_salt('bf')),
 3, 4);

-- =====================================================
-- 6. SERVICES
-- =====================================================

INSERT INTO service (
    nom,
    id_etablissement,
    duree_moyenne,
    heure_ouverture,
    heure_fermeture,
    prefixe_ticket
)
VALUES

-- BNI

('Depot de dossier', 1, 10, '08:00', '16:00', 'A'),
('Depot argent', 1, 5, '08:00', '16:00', 'B'),
('Retrait argent', 1, 5, '08:00', '16:00', 'C'),
('Ouverture de compte', 1, 20, '08:00', '16:00', 'D'),

-- BOA

('Depot de dossier', 2, 10, '08:00', '16:00', 'A'),
('Retrait argent', 2, 5, '08:00', '16:00', 'B'),

-- Hopital

('Consultation generale', 3, 15, '07:00', '17:00', 'H'),
('Consultation dentaire', 3, 30, '08:00', '17:00', 'D'),
('Prise de sang', 3, 10, '07:00', '12:00', 'P'),
('Recuperation des resultats', 3, 5, '08:00', '16:00', 'R'),

-- Cabinet dentaire

('Consultation dentaire', 4, 15, '08:00', '17:00', 'S'),

-- Administration

('Depot de dossier', 5, 10, '08:00', '16:00', 'A'),
('Recuperation de document', 5, 5, '08:00', '16:00', 'B');

-- =====================================================
-- 7. AFFECTATION DES RESPONSABLES
-- =====================================================

INSERT INTO affectation (
    id_responsable,
    id_service
)
VALUES

-- Responsable BNI

(9, 1),
(9, 2),
(9, 3),
(9, 4),

-- Responsable consultation generale

(10, 7),

-- Responsable consultation dentaire

(11, 8),

-- Responsable laboratoire

(12, 9),
(12, 10),

-- Responsable cabinet dentaire

(13, 11);

-- =====================================================
-- 8. CREATION DES FILES D'ATTENTE
-- =====================================================

INSERT INTO file_attente (
    id_service,
    date_file,
    heure_ouverture,
    statut
)
SELECT
    id_service,
    CURRENT_DATE,
    NOW(),
    'OUVERTE'
FROM service
WHERE statut = TRUE
ORDER BY id_service;

COMMIT;

-- =====================================================
-- 9. CREATION DE CINQ TICKETS DE DEMONSTRATION
-- =====================================================

SELECT prendre_ticket(1, 1, 15);
SELECT prendre_ticket(2, 1, 20);
SELECT prendre_ticket(3, 1, 30);
SELECT prendre_ticket(4, 1, 10);
SELECT prendre_ticket(5, 1, 15);
