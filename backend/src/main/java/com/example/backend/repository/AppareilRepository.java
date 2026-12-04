package com.example.backend.repository;

import com.example.backend.model.Appareil;
import com.example.backend.repository.UtilisateurRepository;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class AppareilRepository extends FirestoreRepository<Appareil> {
    private final UtilisateurRepository utilisateurs;

    public AppareilRepository(FirestoreAccess firestore, UtilisateurRepository utilisateurs) {
        super(firestore, "appareils");
        this.utilisateurs = utilisateurs;
    }

    @Override
    protected Appareil fromDocument(Map<String, Object> document) {
        Appareil appareil = new Appareil();
        appareil.setIdAppareil(integer(document, "id_appareil"));
        Integer userId = integer(document, "id_utilisateur");
        appareil.setUtilisateur(userId == null ? null : utilisateurs.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Utilisateur introuvable: " + userId)));
        appareil.setTokenPush(string(document, "token_push"));
        appareil.setPlateforme(string(document, "plateforme"));
        appareil.setActif(bool(document, "actif"));
        appareil.setDateCreation(offsetDateTime(document, "date_creation"));
        appareil.setDerniereUtilisation(offsetDateTime(document, "derniere_utilisation"));
        return appareil;
    }

    @Override
    protected Map<String, Object> toDocument(Appareil appareil) {
        Map<String, Object> document = new HashMap<>();
        put(document, "id_appareil", appareil.getIdAppareil());
        put(document, "id_utilisateur", appareil.getUtilisateur() == null
                ? null : appareil.getUtilisateur().getIdUtilisateur());
        put(document, "token_push", appareil.getTokenPush());
        put(document, "plateforme", appareil.getPlateforme());
        put(document, "actif", appareil.getActif());
        put(document, "date_creation", appareil.getDateCreation() == null
                ? null : appareil.getDateCreation().toString());
        put(document, "derniere_utilisation", appareil.getDerniereUtilisation() == null
                ? null : appareil.getDerniereUtilisation().toString());
        return document;
    }

    @Override protected Integer getId(Appareil value) { return value.getIdAppareil(); }
    @Override protected void setId(Appareil value, Integer id) { value.setIdAppareil(id); }

    public Optional<Appareil> findByTokenPush(String token) {
        return findAll().stream()
                .filter(appareil -> token.equals(appareil.getTokenPush()))
                .findFirst();
    }

    public List<Appareil> findByUtilisateurIdUtilisateurAndActifTrue(Integer userId) {
        return findAll().stream()
                .filter(appareil -> appareil.getUtilisateur() != null
                        && userId.equals(appareil.getUtilisateur().getIdUtilisateur()))
                .filter(appareil -> Boolean.TRUE.equals(appareil.getActif()))
                .toList();
    }
}
