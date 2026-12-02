package com.example.backend.security;

public record JwtClaims(
        Integer utilisateurId,
        String email,
        String role,
        Integer idEtablissement,
        long expiresAt
) {}
