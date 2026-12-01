SELECT * FROM categorie;

SELECT DISTINCT ville
FROM lieu
ORDER BY ville;

SELECT *
FROM lieu
WHERE ville = 'Antananarivo';

--- Recherche banque 

SELECT
    e.id_etablissement,
    e.nom,
    c.nom AS categorie,
    l.ville,
    l.quartier,
    e.adresse
FROM etablissement e
JOIN categorie c
    ON e.id_categorie = c.id_categorie
JOIN lieu l
    ON e.id_lieu = l.id_lieu
WHERE c.nom = 'Banque'
AND l.ville = 'Antananarivo'
AND l.quartier = 'Analakely'
AND e.statut = TRUE;

--- Affiche le service de BNI 

SELECT
    id_service,
    nom,
    duree_moyenne,
    prefixe_ticket
FROM service
WHERE id_etablissement = 1
AND statut = TRUE;

--- Affiche le file d'attente 

SELECT
    numero,
    position,
    personnes_avant,
    temps_attente_minutes,
    heure_passage_estimee,
    statut
FROM v_suivi_ticket
WHERE id_file = 1
ORDER BY ordre_passage;

-- Report du passage du client 

SELECT reporter_ticket(3, 3);

-- Après le report
SELECT
    numero,
    ordre_passage,
    position,
    nombre_reports,
    temps_attente_minutes
FROM v_suivi_ticket
WHERE id_file = 1
ORDER BY ordre_passage;

--- Appeler le premier client 
SELECT appeler_prochain(1, 9);

SELECT
    numero,
    statut,
    heure_appel,
    heure_expiration
FROM ticket
WHERE id_ticket = 1;

--- Demarer le service

SELECT demarrer_service(1, 9);

--- terminer le service 

SELECT terminer_service(1, 9);

SELECT
    numero,
    statut,
    heure_debut,
    heure_fin
FROM ticket
WHERE id_ticket = 1;

--- Appeler le client suivant 

SELECT appeler_prochain(1, 9);

--- Simuler un client absent 

BEGIN;

-- Simulation uniquement

UPDATE ticket
SET heure_appel = NOW() - INTERVAL '6 minutes',
    heure_expiration = NOW() - INTERVAL '1 minute'
WHERE id_ticket = 2;

SELECT expirer_ticket(2, 9);

SELECT numero, statut
FROM ticket
WHERE id_ticket = 2;

ROLLBACK;

--- Vérifications notifications 

SELECT notifier_tours_proches();

SELECT
    id_notification,
    id_utilisateur,
    titre,
    message,
    date_creation,
    est_lue
FROM notification
ORDER BY date_creation DESC;

---Vérifier l'historique 

SELECT
    t.numero,
    h.action,
    h.ancien_statut,
    h.nouveau_statut,
    h.date_action
FROM historique h
JOIN ticket t
    ON t.id_ticket = h.id_ticket
ORDER BY h.date_action;

---Requete pour le tableau de bord

SELECT
    COUNT(*) FILTER (
        WHERE t.statut = 'EN_ATTENTE'
    ) AS clients_en_attente,

    COUNT(*) FILTER (
        WHERE t.statut = 'TERMINE'
    ) AS clients_traites,

    COUNT(*) FILTER (
        WHERE t.statut = 'EXPIRE'
    ) AS clients_absents,

    COUNT(*) FILTER (
        WHERE t.statut = 'ANNULE'
    ) AS tickets_annules,

    COUNT(*) FILTER (
        WHERE t.nombre_reports > 0
    ) AS tickets_reportes,

    ROUND(
        AVG(
            EXTRACT(
                EPOCH FROM (t.heure_debut - t.date_creation)
            ) / 60
        ), 2
    ) AS temps_moyen_attente

FROM ticket t
JOIN file_attente f
    ON t.id_file = f.id_file
JOIN service s
    ON f.id_service = s.id_service
WHERE s.id_etablissement = 1
AND f.date_file = CURRENT_DATE;







