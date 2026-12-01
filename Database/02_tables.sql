
-- =====================================================
-- PROJET QUEUEFREE
-- Création des tables PostgreSQL
-- =====================================================

BEGIN;

-- =====================================================
-- 1. TABLE ROLE
-- =====================================================

CREATE TABLE role (
    id_role INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nom VARCHAR(50) NOT NULL UNIQUE,

    CONSTRAINT chk_role
        CHECK (nom IN (
            'CLIENT',
            'MANAGER',
            'RESPONSABLE'
        ))
);

-- =====================================================
-- 2. TABLE CATEGORIE
-- =====================================================

CREATE TABLE categorie (
    id_categorie INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nom VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    icone VARCHAR(255)
);

-- =====================================================
-- 3. TABLE LIEU
-- =====================================================

CREATE TABLE lieu (
    id_lieu INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ville VARCHAR(100) NOT NULL,
    quartier VARCHAR(100) NOT NULL,

    CONSTRAINT uq_lieu
        UNIQUE (ville, quartier)
);

-- =====================================================
-- 4. TABLE ETABLISSEMENT
-- =====================================================

CREATE TABLE etablissement (
    id_etablissement INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nom VARCHAR(150) NOT NULL,
    description TEXT,
    adresse VARCHAR(255) NOT NULL,
    telephone VARCHAR(20),
    logo VARCHAR(255),

    id_categorie INTEGER NOT NULL,
    id_lieu INTEGER NOT NULL,

    heure_ouverture TIME NOT NULL,
    heure_fermeture TIME NOT NULL,

    statut BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_etablissement_categorie
        FOREIGN KEY (id_categorie)
        REFERENCES categorie(id_categorie),

    CONSTRAINT fk_etablissement_lieu
        FOREIGN KEY (id_lieu)
        REFERENCES lieu(id_lieu),

    CONSTRAINT chk_horaire_etablissement
        CHECK (heure_fermeture > heure_ouverture)
);

-- =====================================================
-- 5. TABLE UTILISATEUR
-- =====================================================

CREATE TABLE utilisateur (
    id_utilisateur INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    telephone VARCHAR(20),
    mot_de_passe VARCHAR(255) NOT NULL,
    adresse VARCHAR(255),
    photo VARCHAR(255),

    id_role INTEGER NOT NULL,
    id_etablissement INTEGER,

    statut BOOLEAN NOT NULL DEFAULT TRUE,
    date_creation TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_utilisateur_role
        FOREIGN KEY (id_role)
        REFERENCES role(id_role),

    CONSTRAINT fk_utilisateur_etablissement
        FOREIGN KEY (id_etablissement)
        REFERENCES etablissement(id_etablissement)
);

-- =====================================================
-- 6. TABLE SERVICE
-- =====================================================

CREATE TABLE service (
    id_service INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    nom VARCHAR(150) NOT NULL,
    description TEXT,

    id_etablissement INTEGER NOT NULL,

    duree_moyenne INTEGER NOT NULL,
    heure_ouverture TIME NOT NULL,
    heure_fermeture TIME NOT NULL,
    prefixe_ticket VARCHAR(10) NOT NULL,

    statut BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_service_etablissement
        FOREIGN KEY (id_etablissement)
        REFERENCES etablissement(id_etablissement),

    CONSTRAINT chk_duree_moyenne
        CHECK (duree_moyenne > 0),

    CONSTRAINT chk_horaire_service
        CHECK (heure_fermeture > heure_ouverture),

    CONSTRAINT uq_service
        UNIQUE (id_etablissement, nom),

    CONSTRAINT uq_prefixe_service
        UNIQUE (id_etablissement, prefixe_ticket)
);

-- =====================================================
-- 7. TABLE AFFECTATION
-- =====================================================

CREATE TABLE affectation (
    id_affectation INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    id_responsable INTEGER NOT NULL,
    id_service INTEGER NOT NULL,

    date_affectation TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    statut BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_affectation_responsable
        FOREIGN KEY (id_responsable)
        REFERENCES utilisateur(id_utilisateur),

    CONSTRAINT fk_affectation_service
        FOREIGN KEY (id_service)
        REFERENCES service(id_service),

    CONSTRAINT uq_affectation
        UNIQUE (id_responsable, id_service)
);

-- =====================================================
-- 8. TABLE FILE_ATTENTE
-- =====================================================

CREATE TABLE file_attente (
    id_file INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    id_service INTEGER NOT NULL,

    date_file DATE NOT NULL DEFAULT CURRENT_DATE,

    heure_ouverture TIMESTAMPTZ,
    heure_fermeture TIMESTAMPTZ,

    dernier_numero INTEGER NOT NULL DEFAULT 0,
    dernier_ordre INTEGER NOT NULL DEFAULT 0,

    statut VARCHAR(30) NOT NULL DEFAULT 'FERMEE',

    CONSTRAINT fk_file_service
        FOREIGN KEY (id_service)
        REFERENCES service(id_service),

    CONSTRAINT chk_statut_file
        CHECK (statut IN (
            'OUVERTE',
            'CLOTURE_EN_COURS',
            'FERMEE'
        )),

    CONSTRAINT uq_file_journaliere
        UNIQUE (id_service, date_file),

    CONSTRAINT chk_compteurs_file
        CHECK (dernier_numero >= 0 AND dernier_ordre >= 0)
);

-- =====================================================
-- 9. TABLE TICKET
-- =====================================================

CREATE TABLE ticket (
    id_ticket INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    numero VARCHAR(20) NOT NULL,

    id_client INTEGER,
    id_file INTEGER NOT NULL,

    ordre_passage INTEGER NOT NULL,

    statut VARCHAR(30) NOT NULL DEFAULT 'EN_ATTENTE',

    date_creation TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    heure_appel TIMESTAMPTZ,
    heure_debut TIMESTAMPTZ,
    heure_fin TIMESTAMPTZ,
    heure_expiration TIMESTAMPTZ,
    heure_report TIMESTAMPTZ,

    nombre_reports INTEGER NOT NULL DEFAULT 0,
    temps_deplacement INTEGER NOT NULL DEFAULT 0,

    origine VARCHAR(20) NOT NULL DEFAULT 'MOBILE',

    CONSTRAINT fk_ticket_client
        FOREIGN KEY (id_client)
        REFERENCES utilisateur(id_utilisateur),

    CONSTRAINT fk_ticket_file
        FOREIGN KEY (id_file)
        REFERENCES file_attente(id_file),

    CONSTRAINT chk_statut_ticket
        CHECK (statut IN (
            'EN_ATTENTE',
            'APPELE',
            'EN_COURS',
            'TERMINE',
            'EXPIRE',
            'ANNULE'
        )),

    CONSTRAINT chk_nombre_reports
        CHECK (nombre_reports BETWEEN 0 AND 1),

    CONSTRAINT chk_temps_deplacement
        CHECK (temps_deplacement >= 0),

    CONSTRAINT chk_ordre_passage
        CHECK (ordre_passage > 0),

    CONSTRAINT chk_origine_ticket
        CHECK (origine IN ('MOBILE', 'SUR_PLACE')),

    CONSTRAINT chk_client_mobile
        CHECK (origine <> 'MOBILE' OR id_client IS NOT NULL),

    CONSTRAINT uq_numero_ticket
        UNIQUE (id_file, numero),

    CONSTRAINT uq_ordre_ticket
        UNIQUE (id_file, ordre_passage)
);

-- =====================================================
-- 10. TABLE HISTORIQUE
-- =====================================================

CREATE TABLE historique (
    id_historique INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    id_ticket INTEGER NOT NULL,
    id_utilisateur INTEGER,

    ancien_statut VARCHAR(30),
    nouveau_statut VARCHAR(30),

    action VARCHAR(50) NOT NULL,
    date_action TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_historique_ticket
        FOREIGN KEY (id_ticket)
        REFERENCES ticket(id_ticket),

    CONSTRAINT fk_historique_utilisateur
        FOREIGN KEY (id_utilisateur)
        REFERENCES utilisateur(id_utilisateur)
);

-- =====================================================
-- 11. TABLE NOTIFICATION
-- =====================================================

CREATE TABLE notification (
    id_notification INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    id_utilisateur INTEGER NOT NULL,
    id_ticket INTEGER NOT NULL,

    titre VARCHAR(150) NOT NULL,
    message TEXT NOT NULL,

    date_creation TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    est_lue BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT fk_notification_utilisateur
        FOREIGN KEY (id_utilisateur)
        REFERENCES utilisateur(id_utilisateur),

    CONSTRAINT fk_notification_ticket
        FOREIGN KEY (id_ticket)
        REFERENCES ticket(id_ticket)
);

COMMIT;
