package com.example.backend.repository;

import com.example.backend.model.FileAttente;
import com.example.backend.model.Ticket;
import com.example.backend.model.Utilisateur;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class TicketRepository extends FirestoreRepository<Ticket> {
    private final FileAttenteRepository files;
    private final UtilisateurRepository utilisateurs;

    public TicketRepository(
            FirestoreAccess firestore,
            FileAttenteRepository files,
            UtilisateurRepository utilisateurs) {
        super(firestore, "tickets");
        this.files = files;
        this.utilisateurs = utilisateurs;
    }

    @Override
    protected Ticket fromDocument(Map<String, Object> document) {
        Ticket ticket = new Ticket();
        ticket.setIdTicket(integer(document, "id_ticket"));
        ticket.setNumero(string(document, "numero"));
        Integer clientId = integer(document, "id_client");
        ticket.setClient(clientId == null ? null : utilisateurs.findById(clientId)
                .orElseThrow(() -> new IllegalStateException("Client introuvable: " + clientId)));
        Integer fileId = integer(document, "id_file");
        ticket.setFileAttente(fileId == null ? null : files.findById(fileId)
                .orElseThrow(() -> new IllegalStateException("File introuvable: " + fileId)));
        ticket.setOrdrePassage(integer(document, "ordre_passage"));
        ticket.setStatut(string(document, "statut"));
        ticket.setDateCreation(offsetDateTime(document, "date_creation"));
        ticket.setHeureAppel(offsetDateTime(document, "heure_appel"));
        ticket.setHeureDebut(offsetDateTime(document, "heure_debut"));
        ticket.setHeureFin(offsetDateTime(document, "heure_fin"));
        ticket.setHeureExpiration(offsetDateTime(document, "heure_expiration"));
        ticket.setHeureReport(offsetDateTime(document, "heure_report"));
        ticket.setNombreReports(integer(document, "nombre_reports"));
        ticket.setTempsDeplacement(integer(document, "temps_deplacement"));
        ticket.setOrigine(string(document, "origine"));
        return ticket;
    }

    @Override
    protected Map<String, Object> toDocument(Ticket ticket) {
        Map<String, Object> document = new HashMap<>();
        put(document, "id_ticket", ticket.getIdTicket());
        put(document, "numero", ticket.getNumero());
        put(document, "id_client", ticket.getClient() == null
                ? null : ticket.getClient().getIdUtilisateur());
        put(document, "id_file", ticket.getFileAttente() == null
                ? null : ticket.getFileAttente().getIdFile());
        put(document, "ordre_passage", ticket.getOrdrePassage());
        put(document, "statut", ticket.getStatut());
        put(document, "date_creation", ticket.getDateCreation() == null
                ? null : ticket.getDateCreation().toString());
        put(document, "heure_appel", text(ticket.getHeureAppel()));
        put(document, "heure_debut", text(ticket.getHeureDebut()));
        put(document, "heure_fin", text(ticket.getHeureFin()));
        put(document, "heure_expiration", text(ticket.getHeureExpiration()));
        put(document, "heure_report", text(ticket.getHeureReport()));
        put(document, "nombre_reports", ticket.getNombreReports());
        put(document, "temps_deplacement", ticket.getTempsDeplacement());
        put(document, "origine", ticket.getOrigine());
        return document;
    }

    @Override protected Integer getId(Ticket value) { return value.getIdTicket(); }
    @Override protected void setId(Ticket value, Integer id) { value.setIdTicket(id); }

    public Ticket saveAndFlush(Ticket ticket) {
        return save(ticket);
    }

    public Ticket saveMobileTicket(Ticket ticket) {
        return firestore.inTransaction(() -> {
            Integer clientId = ticket.getClient().getIdUtilisateur();
            String guardId = clientId.toString();
            if (firestore.get("active_tickets", guardId) != null) {
                throw new TicketActifExistantException();
            }
            Ticket saved = super.save(ticket);
            firestore.set("active_tickets", guardId, Map.of("id_ticket", saved.getIdTicket()));
            return saved;
        });
    }

    @Override
    public Ticket save(Ticket ticket) {
        Ticket saved = super.save(ticket);
        if (ticket.getClient() != null
                && List.of("TERMINE", "ANNULE", "EXPIRE").contains(ticket.getStatut())) {
            String guardId = ticket.getClient().getIdUtilisateur().toString();
            Map<String, Object> guard = firestore.get("active_tickets", guardId);
            if (guard != null && integer(guard, "id_ticket").equals(ticket.getIdTicket())) {
                firestore.delete("active_tickets", guardId);
            }
        }
        return saved;
    }

    public Optional<Ticket> findFirstByClientIdUtilisateurAndStatutInOrderByDateCreationDesc(
            Integer clientId, Collection<String> statuses) {
        return findAll().stream()
                .filter(ticket -> ticket.getClient() != null
                        && clientId.equals(ticket.getClient().getIdUtilisateur()))
                .filter(ticket -> statuses.contains(ticket.getStatut()))
                .sorted(Comparator.comparing(Ticket::getDateCreation,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .findFirst();
    }

    public boolean existsByClientIdUtilisateurAndStatutIn(Integer clientId, Collection<String> statuses) {
        return findAll().stream()
                .anyMatch(ticket -> ticket.getClient() != null
                        && clientId.equals(ticket.getClient().getIdUtilisateur())
                        && statuses.contains(ticket.getStatut()));
    }

    public List<Ticket> findByClientIdUtilisateurOrderByDateCreationDesc(Integer clientId) {
        return findAll().stream()
                .filter(ticket -> ticket.getClient() != null
                        && clientId.equals(ticket.getClient().getIdUtilisateur()))
                .sorted(Comparator.comparing(Ticket::getDateCreation,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    public List<Ticket> findByFileAttenteIdFileOrderByOrdrePassageAsc(Integer fileId) {
        return findAll().stream()
                .filter(ticket -> inFile(ticket, fileId))
                .sorted(Comparator.comparing(Ticket::getOrdrePassage,
                        Comparator.nullsLast(Integer::compareTo)))
                .toList();
    }

    public List<Ticket> findByFileAttenteIdFileAndStatutOrderByOrdrePassageAsc(
            Integer fileId, String status) {
        return findByFileAttenteIdFileOrderByOrdrePassageAsc(fileId).stream()
                .filter(ticket -> status.equals(ticket.getStatut()))
                .toList();
    }

    public List<Ticket> findByFileAttenteIdFileAndStatutInOrderByOrdrePassageAsc(
            Integer fileId, Collection<String> statuses) {
        return findByFileAttenteIdFileOrderByOrdrePassageAsc(fileId).stream()
                .filter(ticket -> statuses.contains(ticket.getStatut()))
                .toList();
    }

    public boolean existsByFileAttenteIdFileAndStatutIn(Integer fileId, Collection<String> statuses) {
        return findAll().stream()
                .anyMatch(ticket -> inFile(ticket, fileId) && statuses.contains(ticket.getStatut()));
    }

    public long countByFileAttenteIdFileAndStatutIn(Integer fileId, Collection<String> statuses) {
        return findAll().stream()
                .filter(ticket -> inFile(ticket, fileId) && statuses.contains(ticket.getStatut()))
                .count();
    }

    public List<Ticket> findByStatutAndHeureExpirationLessThanEqual(
            String status, OffsetDateTime deadline) {
        return findAll().stream()
                .filter(ticket -> status.equals(ticket.getStatut()))
                .filter(ticket -> ticket.getHeureExpiration() != null
                        && !ticket.getHeureExpiration().isAfter(deadline))
                .toList();
    }

    public List<Ticket> findByStatutInAndFileAttenteDateFile(
            Collection<String> statuses, java.time.LocalDate date) {
        return findAll().stream()
                .filter(ticket -> statuses.contains(ticket.getStatut()))
                .filter(ticket -> ticket.getFileAttente() != null
                        && date.equals(ticket.getFileAttente().getDateFile()))
                .toList();
    }

    public Optional<Ticket> findByIdForUpdate(Integer id) {
        return findById(id);
    }

    public List<Ticket> findWaitingForUpdate(Integer fileId) {
        return findByFileAttenteIdFileAndStatutOrderByOrdrePassageAsc(fileId, "EN_ATTENTE");
    }

    public List<Ticket> findForStats(
            Collection<Integer> serviceIds, OffsetDateTime from, OffsetDateTime to) {
        return findAll().stream()
                .filter(ticket -> ticket.getFileAttente() != null
                        && ticket.getFileAttente().getService() != null
                        && serviceIds.contains(ticket.getFileAttente().getService().getIdService()))
                .filter(ticket -> ticket.getDateCreation() != null
                        && !ticket.getDateCreation().isBefore(from)
                        && ticket.getDateCreation().isBefore(to))
                .sorted(Comparator.comparing(Ticket::getDateCreation).reversed())
                .toList();
    }

    private static boolean inFile(Ticket ticket, Integer fileId) {
        return ticket.getFileAttente() != null
                && fileId.equals(ticket.getFileAttente().getIdFile());
    }

    private static String text(OffsetDateTime value) {
        return value == null ? null : value.toString();
    }
}
