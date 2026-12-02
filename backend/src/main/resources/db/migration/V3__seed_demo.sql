INSERT INTO role (nom)
VALUES ('CLIENT'), ('MANAGER'), ('RESPONSABLE')
ON CONFLICT (nom) DO NOTHING;

INSERT INTO categorie (nom, description, icone) VALUES
    ('Banque', 'Services bancaires', 'bank'),
    ('Hopital', 'Services hospitaliers', 'hospital'),
    ('Administration', 'Services administratifs', 'building'),
    ('Dentiste', 'Services dentaires', 'tooth')
ON CONFLICT (nom) DO NOTHING;

INSERT INTO lieu (ville, quartier) VALUES
    ('Antananarivo', 'Analakely'),
    ('Antananarivo', 'Anosy'),
    ('Antananarivo', 'Ivato'),
    ('Antananarivo', 'Ankorondrano'),
    ('Antananarivo', 'Behoririka'),
    ('Antsirabe', 'Centre-ville'),
    ('Toamasina', 'Centre-ville'),
    ('Mahajanga', 'Centre-ville')
ON CONFLICT (ville, quartier) DO NOTHING;

INSERT INTO etablissement (nom, description, adresse, id_categorie, id_lieu, heure_ouverture, heure_fermeture)
SELECT v.nom, v.description, v.adresse, c.id_categorie, l.id_lieu, v.ouverture, v.fermeture
FROM (VALUES
    ('BNI Analakely', 'Agence bancaire de demonstration', 'Analakely', 'Banque', 'Antananarivo', 'Analakely', '08:00'::time, '16:00'::time),
    ('BOA Analakely', 'Agence bancaire de demonstration', 'Analakely', 'Banque', 'Antananarivo', 'Analakely', '08:00'::time, '16:00'::time),
    ('Hopital Horizon', 'Hopital de demonstration', 'Anosy', 'Hopital', 'Antananarivo', 'Anosy', '07:00'::time, '17:00'::time),
    ('Cabinet Sourire', 'Cabinet dentaire de demonstration', 'Ivato', 'Dentiste', 'Antananarivo', 'Ivato', '08:00'::time, '17:00'::time),
    ('Centre administratif', 'Services administratifs', 'Analakely', 'Administration', 'Antananarivo', 'Analakely', '08:00'::time, '16:00'::time)
) AS v(nom, description, adresse, categorie, ville, quartier, ouverture, fermeture)
JOIN categorie c ON c.nom = v.categorie
JOIN lieu l ON l.ville = v.ville AND l.quartier = v.quartier
WHERE NOT EXISTS (SELECT 1 FROM etablissement e WHERE e.nom = v.nom);

INSERT INTO utilisateur (nom, prenom, email, mot_de_passe, id_role, id_etablissement)
SELECT v.nom, v.prenom, v.email,
       '$2y$10$wmEuau6B.hvz9RpxK96RTO0rZuqWGc2MePUOv4Vkal9adgQ2kfJuq',
       r.id_role, e.id_etablissement
FROM (VALUES
    ('RAKOTO', 'Jean', 'client1@example.com', 'CLIENT', NULL::text),
    ('RASOA', 'Marie', 'client2@example.com', 'CLIENT', NULL::text),
    ('RABE', 'Paul', 'client3@example.com', 'CLIENT', NULL::text),
    ('RANAIVO', 'Sarah', 'client4@example.com', 'CLIENT', NULL::text),
    ('RAKOTO', 'Lucas', 'client5@example.com', 'CLIENT', NULL::text),
    ('Manager', 'BNI', 'manager.bni@example.com', 'MANAGER', 'BNI Analakely'),
    ('Manager', 'Hopital', 'manager.hopital@example.com', 'MANAGER', 'Hopital Horizon'),
    ('Manager', 'Dentiste', 'manager.dentiste@example.com', 'MANAGER', 'Cabinet Sourire'),
    ('Responsable', 'BNI', 'responsable.bni@example.com', 'RESPONSABLE', 'BNI Analakely'),
    ('Responsable', 'Consultation', 'responsable.consultation@example.com', 'RESPONSABLE', 'Hopital Horizon'),
    ('Responsable', 'Dentaire', 'responsable.dentaire@example.com', 'RESPONSABLE', 'Hopital Horizon'),
    ('Responsable', 'Laboratoire', 'responsable.laboratoire@example.com', 'RESPONSABLE', 'Hopital Horizon'),
    ('Responsable', 'Cabinet', 'responsable.cabinet@example.com', 'RESPONSABLE', 'Cabinet Sourire')
) AS v(nom, prenom, email, role_nom, etab_nom)
JOIN role r ON r.nom = v.role_nom
LEFT JOIN etablissement e ON e.nom = v.etab_nom
WHERE NOT EXISTS (SELECT 1 FROM utilisateur u WHERE LOWER(u.email) = LOWER(v.email));

INSERT INTO service (nom, id_etablissement, duree_moyenne, heure_ouverture, heure_fermeture, prefixe_ticket)
SELECT v.nom, e.id_etablissement, v.duree, v.ouverture, v.fermeture, v.prefixe
FROM (VALUES
    ('Depot de dossier', 'BNI Analakely', 10, '08:00'::time, '16:00'::time, 'A'),
    ('Depot argent', 'BNI Analakely', 5, '08:00'::time, '16:00'::time, 'B'),
    ('Retrait argent', 'BNI Analakely', 5, '08:00'::time, '16:00'::time, 'C'),
    ('Ouverture de compte', 'BNI Analakely', 20, '08:00'::time, '16:00'::time, 'D'),
    ('Depot de dossier', 'BOA Analakely', 10, '08:00'::time, '16:00'::time, 'A'),
    ('Retrait argent', 'BOA Analakely', 5, '08:00'::time, '16:00'::time, 'B'),
    ('Consultation generale', 'Hopital Horizon', 15, '07:00'::time, '17:00'::time, 'H'),
    ('Consultation dentaire', 'Hopital Horizon', 30, '08:00'::time, '17:00'::time, 'D'),
    ('Prise de sang', 'Hopital Horizon', 10, '07:00'::time, '12:00'::time, 'P'),
    ('Recuperation des resultats', 'Hopital Horizon', 5, '08:00'::time, '16:00'::time, 'R'),
    ('Consultation dentaire', 'Cabinet Sourire', 15, '08:00'::time, '17:00'::time, 'S'),
    ('Depot de dossier', 'Centre administratif', 10, '08:00'::time, '16:00'::time, 'A'),
    ('Recuperation de document', 'Centre administratif', 5, '08:00'::time, '16:00'::time, 'B')
) AS v(nom, etab_nom, duree, ouverture, fermeture, prefixe)
JOIN etablissement e ON e.nom = v.etab_nom
WHERE NOT EXISTS (
    SELECT 1 FROM service s
    WHERE s.id_etablissement = e.id_etablissement AND s.nom = v.nom
);

INSERT INTO affectation (id_responsable, id_service)
SELECT u.id_utilisateur, s.id_service
FROM (VALUES
    ('responsable.bni@example.com', 'BNI Analakely', 'Depot de dossier'),
    ('responsable.bni@example.com', 'BNI Analakely', 'Depot argent'),
    ('responsable.bni@example.com', 'BNI Analakely', 'Retrait argent'),
    ('responsable.bni@example.com', 'BNI Analakely', 'Ouverture de compte'),
    ('responsable.consultation@example.com', 'Hopital Horizon', 'Consultation generale'),
    ('responsable.dentaire@example.com', 'Hopital Horizon', 'Consultation dentaire'),
    ('responsable.laboratoire@example.com', 'Hopital Horizon', 'Prise de sang'),
    ('responsable.laboratoire@example.com', 'Hopital Horizon', 'Recuperation des resultats'),
    ('responsable.cabinet@example.com', 'Cabinet Sourire', 'Consultation dentaire')
) AS v(email, etab_nom, service_nom)
JOIN utilisateur u ON LOWER(u.email) = LOWER(v.email)
JOIN etablissement e ON e.nom = v.etab_nom
JOIN service s ON s.id_etablissement = e.id_etablissement AND s.nom = v.service_nom
WHERE NOT EXISTS (
    SELECT 1 FROM affectation a
    WHERE a.id_responsable = u.id_utilisateur AND a.id_service = s.id_service
);

INSERT INTO file_attente (id_service, date_file, heure_ouverture, statut)
SELECT s.id_service, CURRENT_DATE, NOW(), 'OUVERTE'
FROM service s
WHERE s.statut = TRUE
  AND NOT EXISTS (
      SELECT 1 FROM file_attente f
      WHERE f.id_service = s.id_service AND f.date_file = CURRENT_DATE
  );
