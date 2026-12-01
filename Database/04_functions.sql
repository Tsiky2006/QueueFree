
-- =====================================================
-- ENREGISTRER UNE ACTION DANS L'HISTORIQUE
-- =====================================================

CREATE OR REPLACE FUNCTION enregistrer_historique(
    p_ticket INTEGER,
    p_utilisateur INTEGER,
    p_ancien_statut VARCHAR,
    p_nouveau_statut VARCHAR,
    p_action VARCHAR
)
RETURNS VOID
LANGUAGE plpgsql
AS $$
BEGIN

    INSERT INTO historique (
        id_ticket,
        id_utilisateur,
        ancien_statut,
        nouveau_statut,
        action
    )
    VALUES (
        p_ticket,
        p_utilisateur,
        p_ancien_statut,
        p_nouveau_statut,
        p_action
    );

END;
$$;

-- =====================================================
-- CREER UNE NOTIFICATION
-- =====================================================

CREATE OR REPLACE FUNCTION notifier_client(
    p_ticket INTEGER,
    p_titre VARCHAR,
    p_message TEXT
)
RETURNS VOID
LANGUAGE plpgsql
AS $$
BEGIN

    INSERT INTO notification (
        id_utilisateur,
        id_ticket,
        titre,
        message
    )
    SELECT
        id_client,
        id_ticket,
        p_titre,
        p_message
    FROM ticket
    WHERE id_ticket = p_ticket
      AND id_client IS NOT NULL;

END;
$$;

-- =====================================================
-- VERIFIER LES DROITS D'UN RESPONSABLE OU MANAGER
-- =====================================================

CREATE OR REPLACE FUNCTION verifier_responsable(
    p_utilisateur INTEGER,
    p_file INTEGER
)
RETURNS VOID
LANGUAGE plpgsql
AS $$
BEGIN

    IF NOT EXISTS (
        SELECT 1
        FROM utilisateur u
        JOIN role r ON r.id_role = u.id_role
        JOIN file_attente f ON f.id_file = p_file
        JOIN service s ON s.id_service = f.id_service
        WHERE u.id_utilisateur = p_utilisateur
          AND u.statut = TRUE
          AND u.id_etablissement = s.id_etablissement
          AND (
              r.nom = 'MANAGER'
              OR (
                  r.nom = 'RESPONSABLE'
                  AND EXISTS (
                      SELECT 1
                      FROM affectation a
                      WHERE a.id_responsable = u.id_utilisateur
                        AND a.id_service = s.id_service
                        AND a.statut = TRUE
                  )
              )
          )
    ) THEN
        RAISE EXCEPTION 'Acces non autorise a cette file';
    END IF;

END;
$$;



CREATE OR REPLACE FUNCTION prendre_ticket(
    p_client INTEGER,
    p_file INTEGER,
    p_temps_deplacement INTEGER DEFAULT 0,
    p_origine VARCHAR DEFAULT 'MOBILE',
    p_responsable INTEGER DEFAULT NULL
)
RETURNS INTEGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_numero INTEGER;
    v_ordre INTEGER;
    v_prefixe VARCHAR(10);
    v_ticket INTEGER;
    v_code VARCHAR(20);
BEGIN

    IF p_origine IS NULL
       OR p_origine NOT IN ('MOBILE', 'SUR_PLACE') THEN
        RAISE EXCEPTION 'Origine invalide';
    END IF;

    IF p_origine = 'MOBILE' AND p_client IS NULL THEN
        RAISE EXCEPTION 'Client obligatoire';
    END IF;

    IF p_origine = 'SUR_PLACE' THEN
        PERFORM verifier_responsable(p_responsable, p_file);
    END IF;

    IF p_client IS NOT NULL AND NOT EXISTS (
        SELECT 1
        FROM utilisateur u
        JOIN role r ON r.id_role = u.id_role
        WHERE u.id_utilisateur = p_client
          AND r.nom = 'CLIENT'
          AND u.statut = TRUE
    ) THEN
        RAISE EXCEPTION 'Client invalide ou inactif';
    END IF;

    -- Verifier et verrouiller la file.
    -- Les compteurs sont modifies dans la meme transaction.

    UPDATE file_attente f
    SET dernier_numero = f.dernier_numero + 1,
        dernier_ordre = f.dernier_ordre + 1
    FROM service s, etablissement e
    WHERE f.id_file = p_file
      AND f.id_service = s.id_service
      AND s.id_etablissement = e.id_etablissement
      AND f.statut = 'OUVERTE'
      AND f.date_file = CURRENT_DATE
      AND s.statut = TRUE
      AND e.statut = TRUE
    RETURNING
        f.dernier_numero,
        f.dernier_ordre,
        s.prefixe_ticket
    INTO v_numero, v_ordre, v_prefixe;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'File inexistante ou fermee';
    END IF;

    -- Generer le numero : A001, A002, etc.

    v_code := v_prefixe ||
        LPAD(
            v_numero::TEXT,
            GREATEST(3, LENGTH(v_numero::TEXT)),
            '0'
        );

    INSERT INTO ticket (
        numero,
        id_client,
        id_file,
        ordre_passage,
        temps_deplacement,
        origine
    )
    VALUES (
        v_code,
        p_client,
        p_file,
        v_ordre,
        p_temps_deplacement,
        p_origine
    )
    RETURNING id_ticket INTO v_ticket;

    PERFORM enregistrer_historique(
        v_ticket,
        COALESCE(p_responsable, p_client),
        NULL,
        'EN_ATTENTE',
        'CREATION'
    );

    PERFORM notifier_client(
        v_ticket,
        'Ticket cree',
        'Votre numero de ticket est ' || v_code
    );

    RETURN v_ticket;

END;
$$;




CREATE OR REPLACE VIEW v_suivi_ticket AS

WITH estimation AS (
    SELECT
        t.id_ticket,
        t.numero,
        t.id_client,
        t.id_file,
        e.nom AS etablissement,
        s.nom AS service,
        t.statut,
        t.ordre_passage,
        t.date_creation,
        t.nombre_reports,
        t.temps_deplacement,

        CASE
            WHEN t.statut = 'EN_ATTENTE' THEN (
                SELECT COUNT(*)
                FROM ticket t2
                WHERE t2.id_file = t.id_file
                  AND (
                      (
                          t2.statut = 'EN_ATTENTE'
                          AND t2.ordre_passage < t.ordre_passage
                      )
                      OR t2.statut IN ('APPELE', 'EN_COURS')
                  )
            )
            ELSE 0
        END AS personnes_avant,

        CASE
            WHEN t.statut = 'EN_ATTENTE' THEN (
                SELECT COALESCE(SUM(
                    CASE
                        WHEN t2.statut = 'EN_ATTENTE'
                             AND t2.ordre_passage < t.ordre_passage
                        THEN s.duree_moyenne

                        WHEN t2.statut = 'APPELE'
                        THEN s.duree_moyenne

                        WHEN t2.statut = 'EN_COURS'
                        THEN GREATEST(
                            0,
                            s.duree_moyenne -
                            EXTRACT(
                                EPOCH FROM (NOW() - t2.heure_debut)
                            ) / 60
                        )

                        ELSE 0
                    END
                ), 0)
                FROM ticket t2
                WHERE t2.id_file = t.id_file
            )
            ELSE 0
        END AS attente_estimee

    FROM ticket t
    JOIN file_attente f
        ON f.id_file = t.id_file
    JOIN service s
        ON s.id_service = f.id_service
    JOIN etablissement e
        ON e.id_etablissement = s.id_etablissement
)

SELECT
    *,
    CASE
        WHEN statut = 'EN_ATTENTE'
        THEN personnes_avant + 1
        ELSE NULL
    END AS position,

    CASE
        WHEN statut = 'EN_ATTENTE'
        THEN CEIL(attente_estimee)::INTEGER
        ELSE NULL
    END AS temps_attente_minutes,

    CASE
        WHEN statut = 'EN_ATTENTE'
        THEN NOW() + MAKE_INTERVAL(
            mins => CEIL(attente_estimee)::INTEGER
        )
        ELSE NULL
    END AS heure_passage_estimee

FROM estimation;


SELECT
    numero,
    etablissement,
    service,
    position,
    personnes_avant,
    temps_attente_minutes,
    heure_passage_estimee
FROM v_suivi_ticket
WHERE id_ticket = 3;



CREATE OR REPLACE FUNCTION reporter_ticket(
    p_ticket INTEGER,
    p_client INTEGER
)
RETURNS VOID
LANGUAGE plpgsql
AS $$
DECLARE
    v_file INTEGER;
    v_ordre INTEGER;
BEGIN

    SELECT id_file INTO v_file
    FROM ticket
    WHERE id_ticket = p_ticket;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Ticket introuvable';
    END IF;

    -- Verrouiller la file avant de modifier le ticket.

    PERFORM 1
    FROM file_attente
    WHERE id_file = v_file
    FOR UPDATE;

    IF NOT EXISTS (
        SELECT 1
        FROM ticket
        WHERE id_ticket = p_ticket
          AND id_client = p_client
          AND statut = 'EN_ATTENTE'
          AND nombre_reports = 0
    ) THEN
        RAISE EXCEPTION 'Report impossible';
    END IF;

    UPDATE file_attente
    SET dernier_ordre = dernier_ordre + 1
    WHERE id_file = v_file
      AND statut IN ('OUVERTE', 'CLOTURE_EN_COURS')
    RETURNING dernier_ordre INTO v_ordre;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'La file est fermee';
    END IF;

    UPDATE ticket
    SET ordre_passage = v_ordre,
        nombre_reports = 1,
        heure_report = NOW()
    WHERE id_ticket = p_ticket;

    PERFORM enregistrer_historique(
        p_ticket,
        p_client,
        'EN_ATTENTE',
        'EN_ATTENTE',
        'REPORT'
    );

    PERFORM notifier_client(
        p_ticket,
        'Passage reporte',
        'Vous avez ete replace a la fin de la file.'
    );

END;
$$;

--- function pour annuler le ticket 



CREATE OR REPLACE FUNCTION annuler_ticket(
    p_ticket INTEGER,
    p_client INTEGER
)
RETURNS VOID
LANGUAGE plpgsql
AS $$
DECLARE
    v_file INTEGER;
BEGIN

    SELECT id_file INTO v_file
    FROM ticket
    WHERE id_ticket = p_ticket;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Ticket introuvable';
    END IF;

    PERFORM 1
    FROM file_attente
    WHERE id_file = v_file
    FOR UPDATE;

    UPDATE ticket
    SET statut = 'ANNULE'
    WHERE id_ticket = p_ticket
      AND id_client = p_client
      AND statut = 'EN_ATTENTE';

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Annulation impossible';
    END IF;

    PERFORM enregistrer_historique(
        p_ticket,
        p_client,
        'EN_ATTENTE',
        'ANNULE',
        'ANNULATION'
    );

    PERFORM notifier_client(
        p_ticket,
        'Ticket annule',
        'Votre ticket a ete annule.'
    );

END;
$$;

--- function pour appeler le prochain client 


CREATE OR REPLACE FUNCTION appeler_prochain(
    p_file INTEGER,
    p_responsable INTEGER
)
RETURNS INTEGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_ticket INTEGER;
BEGIN

    PERFORM verifier_responsable(p_responsable, p_file);

    PERFORM 1
    FROM file_attente
    WHERE id_file = p_file
      AND statut IN ('OUVERTE', 'CLOTURE_EN_COURS')
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'File fermee';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM ticket
        WHERE id_file = p_file
          AND statut IN ('APPELE', 'EN_COURS')
    ) THEN
        RAISE EXCEPTION 'Un client est deja pris en charge';
    END IF;

    SELECT id_ticket INTO v_ticket
    FROM ticket
    WHERE id_file = p_file
      AND statut = 'EN_ATTENTE'
    ORDER BY ordre_passage
    LIMIT 1
    FOR UPDATE;

    IF NOT FOUND THEN
        RETURN NULL;
    END IF;

    UPDATE ticket
    SET statut = 'APPELE',
        heure_appel = NOW(),
        heure_expiration = NOW() + INTERVAL '5 minutes'
    WHERE id_ticket = v_ticket;

    PERFORM enregistrer_historique(
        v_ticket,
        p_responsable,
        'EN_ATTENTE',
        'APPELE',
        'APPEL'
    );

    PERFORM notifier_client(
        v_ticket,
        'C est votre tour !',
        'Veuillez vous presenter dans les 5 minutes.'
    );

    RETURN v_ticket;

END;
$$;


--- function pour demarer un service 


CREATE OR REPLACE FUNCTION demarrer_service(
    p_ticket INTEGER,
    p_responsable INTEGER
)
RETURNS VOID
LANGUAGE plpgsql
AS $$
DECLARE
    v_file INTEGER;
BEGIN

    SELECT id_file INTO v_file
    FROM ticket
    WHERE id_ticket = p_ticket;

    PERFORM verifier_responsable(
        p_responsable,
        v_file
    );

    PERFORM 1
    FROM file_attente
    WHERE id_file = v_file
    FOR UPDATE;

    UPDATE ticket
    SET statut = 'EN_COURS',
        heure_debut = NOW()
    WHERE id_ticket = p_ticket
      AND statut = 'APPELE'
      AND heure_expiration >= CLOCK_TIMESTAMP();

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Ticket non valide ou delai depasse';
    END IF;

    PERFORM enregistrer_historique(
        p_ticket,
        p_responsable,
        'APPELE',
        'EN_COURS',
        'DEBUT_SERVICE'
    );

END;
$$;

-- function pour terminer le service 


CREATE OR REPLACE FUNCTION terminer_service(
    p_ticket INTEGER,
    p_responsable INTEGER
)
RETURNS VOID
LANGUAGE plpgsql
AS $$
DECLARE
    v_file INTEGER;
BEGIN

    SELECT id_file INTO v_file
    FROM ticket
    WHERE id_ticket = p_ticket;

    PERFORM verifier_responsable(
        p_responsable,
        v_file
    );

    PERFORM 1
    FROM file_attente
    WHERE id_file = v_file
    FOR UPDATE;

    UPDATE ticket
    SET statut = 'TERMINE',
        heure_fin = NOW()
    WHERE id_ticket = p_ticket
      AND statut = 'EN_COURS';

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Ce ticket ne peut pas etre termine';
    END IF;

    PERFORM enregistrer_historique(
        p_ticket,
        p_responsable,
        'EN_COURS',
        'TERMINE',
        'FIN_SERVICE'
    );

    PERFORM notifier_client(
        p_ticket,
        'Service termine',
        'Merci pour votre visite.'
    );

END;
$$;


--- function pour generer le function absents 

CREATE OR REPLACE FUNCTION expirer_ticket(
    p_ticket INTEGER,
    p_responsable INTEGER
)
RETURNS VOID
LANGUAGE plpgsql
AS $$
DECLARE
    v_file INTEGER;
BEGIN

    SELECT id_file INTO v_file
    FROM ticket
    WHERE id_ticket = p_ticket;

    PERFORM verifier_responsable(
        p_responsable,
        v_file
    );

    PERFORM 1
    FROM file_attente
    WHERE id_file = v_file
    FOR UPDATE;

    UPDATE ticket
    SET statut = 'EXPIRE'
    WHERE id_ticket = p_ticket
      AND statut = 'APPELE'
      AND heure_expiration <= CLOCK_TIMESTAMP();

    IF NOT FOUND THEN
        RAISE EXCEPTION
            'Ticket non appele ou delai non depasse';
    END IF;

    PERFORM enregistrer_historique(
        p_ticket,
        p_responsable,
        'APPELE',
        'EXPIRE',
        'CLIENT_ABSENT'
    );

    PERFORM notifier_client(
        p_ticket,
        'Ticket expire',
        'Vous avez rate votre tour. Prenez un nouveau ticket.'
    );

END;
$$;


--- function dont le tour du client approche 


CREATE OR REPLACE FUNCTION notifier_tours_proches()
RETURNS VOID
LANGUAGE plpgsql
AS $$
BEGIN

    INSERT INTO notification (
        id_utilisateur,
        id_ticket,
        titre,
        message
    )
    SELECT
        v.id_client,
        v.id_ticket,
        'Votre tour approche',
        'Temps d attente estime : '
            || v.temps_attente_minutes
            || ' minutes. Preparez votre deplacement.'
    FROM v_suivi_ticket v
    WHERE v.statut = 'EN_ATTENTE'
      AND v.id_client IS NOT NULL
      AND v.temps_attente_minutes <= v.temps_deplacement + 5
      AND NOT EXISTS (
          SELECT 1
          FROM notification n
          WHERE n.id_ticket = v.id_ticket
            AND n.titre = 'Votre tour approche'
      );

END;
$$;
 


