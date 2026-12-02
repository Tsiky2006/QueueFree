package com.example.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public final class AuthDtos {
    private AuthDtos() {}

    public record RegisterRequest(
            @NotBlank @Size(max = 100) String nom,
            @NotBlank @Size(max = 100) String prenom,
            @NotBlank @Email @Size(max = 150) String email,
            @Size(max = 20) String telephone,
            @NotBlank @Size(min = 8, max = 72) String motDePasse,
            @Size(max = 255) String adresse
    ) {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String motDePasse
    ) {}

    public record UserDto(
            Integer id,
            String nom,
            String prenom,
            String email,
            String telephone,
            String adresse,
            String photo,
            String role,
            Integer idEtablissement,
            String etablissement,
            Boolean statut,
            OffsetDateTime dateCreation
    ) {}

    public record AuthResponse(
            String token,
            String type,
            long expiresIn,
            UserDto utilisateur
    ) {}

    public record UpdateProfileRequest(
            @Size(max = 100) String nom,
            @Size(max = 100) String prenom,
            @Size(max = 20) String telephone,
            @Size(max = 255) String adresse,
            @Size(max = 255) String photo
    ) {}

    public record AppareilRequest(
            @NotBlank @Size(max = 255) String tokenPush,
            @Size(max = 20) String plateforme
    ) {}

    public record AppareilDto(
            Integer id,
            String tokenPush,
            String plateforme,
            Boolean actif,
            OffsetDateTime derniereUtilisation
    ) {}
}
