package com.example.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;
import java.time.OffsetDateTime;

public final class AdminDtos {
    private AdminDtos() {}

    public record UpdateEtablissementRequest(
            @Size(max = 150) String nom,
            String description,
            @Size(max = 255) String adresse,
            @Size(max = 20) String telephone,
            @Size(max = 255) String logo,
            Integer idCategorie,
            Integer idLieu,
            String ville,
            String quartier,
            LocalTime heureOuverture,
            LocalTime heureFermeture,
            Boolean statut
    ) {}

    public record ServiceRequest(
            @NotBlank @Size(max = 150) String nom,
            String description,
            @NotNull @Positive Integer dureeMoyenne,
            @NotNull LocalTime heureOuverture,
            @NotNull LocalTime heureFermeture,
            @NotBlank @Size(max = 10) String prefixeTicket,
            Boolean statut
    ) {}

    public record UpdateServiceRequest(
            @Size(max = 150) String nom,
            String description,
            @Positive Integer dureeMoyenne,
            LocalTime heureOuverture,
            LocalTime heureFermeture,
            @Size(max = 10) String prefixeTicket,
            Boolean statut
    ) {}

    public record ResponsableRequest(
            @NotBlank @Size(max = 100) String nom,
            @NotBlank @Size(max = 100) String prenom,
            @NotBlank @Email @Size(max = 150) String email,
            @Size(max = 20) String telephone,
            @NotBlank @Size(min = 8, max = 72) String motDePasse,
            @Size(max = 255) String adresse
    ) {}

    public record AffectationRequest(
            @NotNull Integer idResponsable,
            @NotNull Integer idService
    ) {}

    public record AffectationDto(
            Integer id,
            Integer idResponsable,
            String responsable,
            String email,
            Integer idService,
            String service,
            Boolean statut,
            OffsetDateTime dateAffectation
    ) {}

    public record FileTicketsDto(
            CatalogueDtos.FileInfoDto file,
            java.util.List<TicketDtos.TicketSuiviDto> tickets
    ) {}
}
