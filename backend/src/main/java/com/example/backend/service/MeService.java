package com.example.backend.service;

import com.example.backend.dto.AuthDtos;
import com.example.backend.model.Appareil;
import com.example.backend.model.Utilisateur;
import com.example.backend.repository.AppareilRepository;
import com.example.backend.repository.UtilisateurRepository;
import com.example.backend.web.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class MeService {
    private final AppareilRepository appareilRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final Clock clock;

    public MeService(
            AppareilRepository appareilRepository,
            UtilisateurRepository utilisateurRepository,
            Clock clock) {
        this.appareilRepository = appareilRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.clock = clock;
    }

    @Transactional
    public AuthDtos.AppareilDto enregistrerAppareil(Integer idUtilisateur, AuthDtos.AppareilRequest request) {
        Utilisateur utilisateur = utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(() -> ApiException.notFound("Utilisateur introuvable"));
        OffsetDateTime now = OffsetDateTime.now(clock);
        Appareil appareil = appareilRepository.findByTokenPush(request.tokenPush().trim())
                .orElseGet(Appareil::new);
        if (appareil.getIdAppareil() == null) {
            appareil.setDateCreation(now);
        }
        appareil.setUtilisateur(utilisateur);
        appareil.setTokenPush(request.tokenPush().trim());
        appareil.setPlateforme(request.plateforme());
        appareil.setActif(true);
        appareil.setDerniereUtilisation(now);
        return toDto(appareilRepository.save(appareil));
    }

    @Transactional(readOnly = true)
    public List<AuthDtos.AppareilDto> appareils(Integer idUtilisateur) {
        return appareilRepository.findByUtilisateurIdUtilisateurAndActifTrue(idUtilisateur)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public void supprimerAppareil(Integer idUtilisateur, String tokenPush) {
        Appareil appareil = appareilRepository.findByTokenPush(tokenPush)
                .orElseThrow(() -> ApiException.notFound("Appareil introuvable"));
        if (!appareil.getUtilisateur().getIdUtilisateur().equals(idUtilisateur)) {
            throw ApiException.forbidden("Cet appareil ne vous appartient pas");
        }
        appareil.setActif(false);
        appareilRepository.save(appareil);
    }

    private AuthDtos.AppareilDto toDto(Appareil appareil) {
        return new AuthDtos.AppareilDto(
                appareil.getIdAppareil(),
                appareil.getTokenPush(),
                appareil.getPlateforme(),
                appareil.getActif(),
                appareil.getDerniereUtilisation()
        );
    }
}
