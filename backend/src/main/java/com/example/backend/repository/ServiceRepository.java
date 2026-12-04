package com.example.backend.repository;

import com.example.backend.model.Etablissement;
import com.example.backend.model.Service;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class ServiceRepository extends FirestoreRepository<Service> {
    private final EtablissementRepository etablissements;

    public ServiceRepository(FirestoreAccess firestore, EtablissementRepository etablissements) {
        super(firestore, "services");
        this.etablissements = etablissements;
    }

    @Override
    protected Service fromDocument(Map<String, Object> document) {
        Service service = new Service();
        service.setIdService(integer(document, "id_service"));
        service.setNom(string(document, "nom"));
        service.setDescription(string(document, "description"));
        Integer idEtablissement = integer(document, "id_etablissement");
        service.setEtablissement(idEtablissement == null ? null : etablissements.findById(idEtablissement)
                .orElseThrow(() -> new IllegalStateException(
                        "Etablissement introuvable: " + idEtablissement)));
        service.setDureeMoyenne(integer(document, "duree_moyenne"));
        service.setHeureOuverture(localTime(document, "heure_ouverture"));
        service.setHeureFermeture(localTime(document, "heure_fermeture"));
        service.setPrefixeTicket(string(document, "prefixe_ticket"));
        service.setStatut(bool(document, "statut"));
        return service;
    }

    @Override
    protected Map<String, Object> toDocument(Service service) {
        Map<String, Object> document = new HashMap<>();
        put(document, "id_service", service.getIdService());
        put(document, "nom", service.getNom());
        put(document, "description", service.getDescription());
        put(document, "id_etablissement", service.getEtablissement() == null
                ? null : service.getEtablissement().getIdEtablissement());
        put(document, "duree_moyenne", service.getDureeMoyenne());
        put(document, "heure_ouverture", service.getHeureOuverture() == null
                ? null : service.getHeureOuverture().toString());
        put(document, "heure_fermeture", service.getHeureFermeture() == null
                ? null : service.getHeureFermeture().toString());
        put(document, "prefixe_ticket", service.getPrefixeTicket());
        put(document, "statut", service.getStatut());
        return document;
    }

    @Override protected Integer getId(Service value) { return value.getIdService(); }
    @Override protected void setId(Service value, Integer id) { value.setIdService(id); }

    public List<Service> findByEtablissementIdEtablissementOrderByNomAsc(Integer idEtablissement) {
        return findAll().stream()
                .filter(service -> belongsTo(service, idEtablissement))
                .sorted(Comparator.comparing(Service::getNom,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    public List<Service> findByEtablissementIdEtablissementAndStatutTrueOrderByNomAsc(Integer idEtablissement) {
        return findByEtablissementIdEtablissementOrderByNomAsc(idEtablissement).stream()
                .filter(service -> Boolean.TRUE.equals(service.getStatut()))
                .toList();
    }

    public List<Service> findByIdServiceInAndStatutTrueOrderByNomAsc(Collection<Integer> ids) {
        return findAll().stream()
                .filter(service -> ids.contains(service.getIdService()))
                .filter(service -> Boolean.TRUE.equals(service.getStatut()))
                .sorted(Comparator.comparing(Service::getNom,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    public Optional<Service> findByIdServiceAndEtablissementIdEtablissement(
            Integer idService, Integer idEtablissement) {
        return findById(idService).filter(service -> belongsTo(service, idEtablissement));
    }

    public boolean existsByEtablissementIdEtablissementAndNomIgnoreCase(
            Integer idEtablissement, String nom) {
        return exists(idEtablissement, nom, null, true);
    }

    public boolean existsByEtablissementIdEtablissementAndNomIgnoreCaseAndIdServiceNot(
            Integer idEtablissement, String nom, Integer idService) {
        return exists(idEtablissement, nom, idService, true);
    }

    public boolean existsByEtablissementIdEtablissementAndPrefixeTicketIgnoreCase(
            Integer idEtablissement, String prefixe) {
        return exists(idEtablissement, prefixe, null, false);
    }

    public boolean existsByEtablissementIdEtablissementAndPrefixeTicketIgnoreCaseAndIdServiceNot(
            Integer idEtablissement, String prefixe, Integer idService) {
        return exists(idEtablissement, prefixe, idService, false);
    }

    public Optional<Service> findByIdForUpdate(Integer id) {
        return findById(id);
    }

    private boolean exists(Integer establishmentId, String value, Integer excludedId, boolean byName) {
        return findAll().stream()
                .filter(service -> belongsTo(service, establishmentId))
                .filter(service -> excludedId == null || !excludedId.equals(service.getIdService()))
                .map(service -> byName ? service.getNom() : service.getPrefixeTicket())
                .anyMatch(existing -> existing != null && existing.equalsIgnoreCase(value));
    }

    private static boolean belongsTo(Service service, Integer establishmentId) {
        Etablissement establishment = service.getEtablissement();
        return establishment != null && establishmentId.equals(establishment.getIdEtablissement());
    }
}
