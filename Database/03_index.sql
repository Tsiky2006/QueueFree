
BEGIN;

-- Un client ne peut avoir qu'un seul ticket actif.

CREATE UNIQUE INDEX uq_ticket_actif_client
ON ticket(id_client)
WHERE id_client IS NOT NULL
AND statut IN ('EN_ATTENTE', 'APPELE', 'EN_COURS');

-- Un seul client appelé ou en cours par file.
-- Nous utilisons un seul guichet par file.

CREATE UNIQUE INDEX uq_ticket_en_traitement
ON ticket(id_file)
WHERE statut IN ('APPELE', 'EN_COURS');

-- Optimisation des recherches

CREATE INDEX idx_etablissement_categorie
ON etablissement(id_categorie);

CREATE INDEX idx_etablissement_lieu
ON etablissement(id_lieu);

CREATE INDEX idx_service_etablissement
ON service(id_etablissement);

CREATE INDEX idx_file_service
ON file_attente(id_service);

CREATE INDEX idx_ticket_file_statut_ordre
ON ticket(id_file, statut, ordre_passage);

CREATE INDEX idx_ticket_client
ON ticket(id_client);

CREATE INDEX idx_historique_ticket
ON historique(id_ticket);

CREATE INDEX idx_notification_utilisateur
ON notification(id_utilisateur, est_lue);

CREATE INDEX idx_affectation_responsable
ON affectation(id_responsable);

CREATE UNIQUE INDEX uq_utilisateur_email_insensible
ON utilisateur(LOWER(email));

COMMIT;
