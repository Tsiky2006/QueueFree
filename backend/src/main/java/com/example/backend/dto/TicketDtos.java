package com.example.backend.dto;

import java.time.OffsetDateTime;

public final class TicketDtos {
    private TicketDtos() {}

    public record CreateTicketRequest(
            Integer tempsDeplacement,
            String origine
    ) {}

    public record TicketSuiviDto(
            Integer id,
            String numero,
            String statut,
            Integer position,
            Integer personnesAvant,
            Long attenteMinutes,
            OffsetDateTime heurePassageEstimee,
            Integer nombreReports,
            Integer tempsDeplacement,
            String origine,
            Integer idFile,
            Integer idService,
            String service,
            Integer idEtablissement,
            String etablissement,
            OffsetDateTime dateCreation,
            OffsetDateTime heureAppel,
            OffsetDateTime heureExpiration,
            OffsetDateTime heureDebut,
            OffsetDateTime heureFin,
            OffsetDateTime heureReport
    ) {}

    public record NotificationDto(
            Integer id,
            Integer idTicket,
            String titre,
            String message,
            String type,
            OffsetDateTime dateCreation,
            Boolean estLue
    ) {}

    public record HistoriqueDto(
            Integer id,
            Integer idTicket,
            String numeroTicket,
            Integer idUtilisateur,
            String ancienStatut,
            String nouveauStatut,
            String action,
            OffsetDateTime dateAction
    ) {}

    public record StatistiquesDto(
            long total,
            long enAttente,
            long appele,
            long enCours,
            long termine,
            long expire,
            long annule,
            long reporte,
            Double attenteMoyenneMinutes,
            Double serviceMoyenMinutes
    ) {}
}
