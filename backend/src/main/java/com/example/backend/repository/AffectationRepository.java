package com.example.backend.repository;

import com.example.backend.model.Affectation;
import com.example.backend.model.Service;
import com.example.backend.model.Utilisateur;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class AffectationRepository extends FirestoreRepository<Affectation> {
    private final UtilisateurRepository utilisateurs;
    private final ServiceRepository services;

    public AffectationRepository(
            FirestoreAccess firestore,
            UtilisateurRepository utilisateurs,
            ServiceRepository services) {
        super(firestore, "affectations");
        this.utilisateurs = utilisateurs;
        this.services = services;
    }

    @Override
    protected Affectation fromDocument(Map<String, Object> document) {
        Affectation affectation = new Affectation();
        affectation.setIdAffectation(integer(document, "id_affectation"));
        Integer userId = integer(document, "id_responsable");
        affectation.setResponsable(userId == null ? null : utilisateurs.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Responsable introuvable: " + userId)));
        Integer serviceId = integer(document, "id_service");
        affectation.setService(serviceId == null ? null : services.findById(serviceId)
                .orElseThrow(() -> new IllegalStateException("Service introuvable: " + serviceId)));
        affectation.setDateAffectation(offsetDateTime(document, "date_affectation"));
        affectation.setStatut(bool(document, "statut"));
        return affectation;
    }

    @Override
    protected Map<String, Object> toDocument(Affectation affectation) {
        Map<String, Object> document = new HashMap<>();
        put(document, "id_affectation", affectation.getIdAffectation());
        put(document, "id_responsable", affectation.getResponsable() == null
                ? null : affectation.getResponsable().getIdUtilisateur());
        put(document, "id_service", affectation.getService() == null
                ? null : affectation.getService().getIdService());
        put(document, "date_affectation", affectation.getDateAffectation() == null
                ? null : affectation.getDateAffectation().toString());
        put(document, "statut", affectation.getStatut());
        return document;
    }

    @Override protected Integer getId(Affectation value) { return value.getIdAffectation(); }
    @Override protected void setId(Affectation value, Integer id) { value.setIdAffectation(id); }

    public List<Affectation> findByResponsableIdUtilisateurAndStatutTrue(Integer userId) {
        return findAll().stream()
                .filter(value -> value.getResponsable() != null
                        && userId.equals(value.getResponsable().getIdUtilisateur()))
                .filter(value -> Boolean.TRUE.equals(value.getStatut()))
                .toList();
    }

    public List<Affectation> findByServiceIdServiceAndStatutTrue(Integer serviceId) {
        return findAll().stream()
                .filter(value -> value.getService() != null
                        && serviceId.equals(value.getService().getIdService()))
                .filter(value -> Boolean.TRUE.equals(value.getStatut()))
                .toList();
    }

    public List<Affectation> findByServiceEtablissementIdEtablissementOrderByResponsableNomAsc(
            Integer establishmentId) {
        return findAll().stream()
                .filter(value -> value.getService() != null
                        && value.getService().getEtablissement() != null
                        && establishmentId.equals(
                                value.getService().getEtablissement().getIdEtablissement()))
                .sorted(Comparator.comparing(
                        value -> value.getResponsable() == null ? null : value.getResponsable().getNom(),
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    public Optional<Affectation> findByResponsableIdUtilisateurAndServiceIdService(
            Integer userId, Integer serviceId) {
        return findAll().stream()
                .filter(value -> value.getResponsable() != null
                        && userId.equals(value.getResponsable().getIdUtilisateur()))
                .filter(value -> value.getService() != null
                        && serviceId.equals(value.getService().getIdService()))
                .findFirst();
    }

    public boolean existsByResponsableIdUtilisateurAndServiceIdServiceAndStatutTrue(
            Integer userId, Integer serviceId) {
        return findByResponsableIdUtilisateurAndServiceIdService(userId, serviceId)
                .filter(value -> Boolean.TRUE.equals(value.getStatut()))
                .isPresent();
    }
}
