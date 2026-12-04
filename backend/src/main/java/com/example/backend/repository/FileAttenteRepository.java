package com.example.backend.repository;

import com.example.backend.model.FileAttente;
import com.example.backend.model.Service;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class FileAttenteRepository extends FirestoreRepository<FileAttente> {
    private final ServiceRepository services;

    public FileAttenteRepository(FirestoreAccess firestore, ServiceRepository services) {
        super(firestore, "files_attente");
        this.services = services;
    }

    @Override
    protected FileAttente fromDocument(Map<String, Object> document) {
        FileAttente file = new FileAttente();
        file.setIdFile(integer(document, "id_file"));
        Integer serviceId = integer(document, "id_service");
        file.setService(serviceId == null ? null : services.findById(serviceId)
                .orElseThrow(() -> new IllegalStateException("Service introuvable: " + serviceId)));
        file.setDateFile(localDate(document, "date_file"));
        file.setHeureOuverture(offsetDateTime(document, "heure_ouverture"));
        file.setHeureFermeture(offsetDateTime(document, "heure_fermeture"));
        file.setDernierNumero(integer(document, "dernier_numero"));
        file.setDernierOrdre(integer(document, "dernier_ordre"));
        file.setStatut(string(document, "statut"));
        file.setFermetureManuelle(bool(document, "fermeture_manuelle"));
        return file;
    }

    @Override
    protected Map<String, Object> toDocument(FileAttente file) {
        Map<String, Object> document = new HashMap<>();
        put(document, "id_file", file.getIdFile());
        put(document, "id_service", file.getService() == null
                ? null : file.getService().getIdService());
        put(document, "date_file", file.getDateFile() == null ? null : file.getDateFile().toString());
        put(document, "heure_ouverture", file.getHeureOuverture() == null
                ? null : file.getHeureOuverture().toString());
        put(document, "heure_fermeture", file.getHeureFermeture() == null
                ? null : file.getHeureFermeture().toString());
        put(document, "dernier_numero", file.getDernierNumero());
        put(document, "dernier_ordre", file.getDernierOrdre());
        put(document, "statut", file.getStatut());
        put(document, "fermeture_manuelle", file.getFermetureManuelle());
        return document;
    }

    @Override protected Integer getId(FileAttente value) { return value.getIdFile(); }
    @Override protected void setId(FileAttente value, Integer id) { value.setIdFile(id); }

    public Optional<FileAttente> findByServiceIdServiceAndDateFile(Integer serviceId, java.time.LocalDate date) {
        return findAll().stream()
                .filter(file -> file.getService() != null
                        && serviceId.equals(file.getService().getIdService()))
                .filter(file -> date.equals(file.getDateFile()))
                .findFirst();
    }

    public List<FileAttente> findByDateFileAndStatutIn(
            java.time.LocalDate date, Collection<String> statuses) {
        return findAll().stream()
                .filter(file -> date.equals(file.getDateFile()))
                .filter(file -> statuses.contains(file.getStatut()))
                .toList();
    }

    public List<FileAttente> findByDateFile(java.time.LocalDate date) {
        return findAll().stream().filter(file -> date.equals(file.getDateFile())).toList();
    }

    public Optional<FileAttente> findByIdForUpdate(Integer id) {
        return findById(id);
    }

    public Optional<FileAttente> findByServiceAndDateForUpdate(
            Integer serviceId, java.time.LocalDate date) {
        return findByServiceIdServiceAndDateFile(serviceId, date);
    }
}
