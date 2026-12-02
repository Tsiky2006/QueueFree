package com.example.backend.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;

public final class CatalogueDtos {
    private CatalogueDtos() {}

    public record CategorieDto(Integer id, String nom, String description, String icone) {}

    public record LieuDto(Integer id, String ville, String quartier) {}

    public record ServiceDto(
            Integer id,
            String nom,
            String description,
            Integer idEtablissement,
            Integer dureeMoyenne,
            LocalTime heureOuverture,
            LocalTime heureFermeture,
            String prefixeTicket,
            Boolean statut,
            Integer idFile,
            String statutFile,
            Boolean accepteNouveauxTickets,
            long enAttente
    ) {}

    public record EtablissementDto(
            Integer id,
            String nom,
            String description,
            String adresse,
            String telephone,
            String logo,
            CategorieDto categorie,
            LieuDto lieu,
            LocalTime heureOuverture,
            LocalTime heureFermeture,
            Boolean statut,
            List<ServiceDto> services
    ) {}

    public record FileInfoDto(
            Integer idFile,
            Integer idService,
            String service,
            Integer idEtablissement,
            String etablissement,
            LocalDate dateFile,
            OffsetDateTime heureOuverture,
            OffsetDateTime heureFermeture,
            Integer dernierNumero,
            Integer dernierOrdre,
            String statut,
            Boolean ouverte,
            Boolean accepteNouveauxTickets,
            long enAttente,
            long appele,
            long enCours,
            long termine,
            long annule,
            long expire,
            Integer idTicketCourant,
            String numeroTicketCourant
    ) {}
}
