package com.example.backend.repository;

import com.example.backend.model.Historique;
import com.example.backend.model.Ticket;
import com.example.backend.model.Utilisateur;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class HistoriqueRepository extends FirestoreRepository<Historique> {
    private final TicketRepository tickets;
    private final UtilisateurRepository utilisateurs;

    public HistoriqueRepository(
            FirestoreAccess firestore,
            TicketRepository tickets,
            UtilisateurRepository utilisateurs) {
        super(firestore, "historiques");
        this.tickets = tickets;
        this.utilisateurs = utilisateurs;
    }

    @Override
    protected Historique fromDocument(Map<String, Object> document) {
        Historique historique = new Historique();
        historique.setIdHistorique(integer(document, "id_historique"));
        Integer ticketId = integer(document, "id_ticket");
        historique.setTicket(ticketId == null ? null : tickets.findById(ticketId)
                .orElseThrow(() -> new IllegalStateException("Ticket introuvable: " + ticketId)));
        Integer userId = integer(document, "id_utilisateur");
        historique.setUtilisateur(userId == null ? null : utilisateurs.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Utilisateur introuvable: " + userId)));
        historique.setAncienStatut(string(document, "ancien_statut"));
        historique.setNouveauStatut(string(document, "nouveau_statut"));
        historique.setAction(string(document, "action"));
        historique.setDateAction(offsetDateTime(document, "date_action"));
        return historique;
    }

    @Override
    protected Map<String, Object> toDocument(Historique historique) {
        Map<String, Object> document = new HashMap<>();
        put(document, "id_historique", historique.getIdHistorique());
        put(document, "id_ticket", historique.getTicket() == null
                ? null : historique.getTicket().getIdTicket());
        put(document, "id_utilisateur", historique.getUtilisateur() == null
                ? null : historique.getUtilisateur().getIdUtilisateur());
        put(document, "ancien_statut", historique.getAncienStatut());
        put(document, "nouveau_statut", historique.getNouveauStatut());
        put(document, "action", historique.getAction());
        put(document, "date_action", historique.getDateAction() == null
                ? null : historique.getDateAction().toString());
        return document;
    }

    @Override protected Integer getId(Historique value) { return value.getIdHistorique(); }
    @Override protected void setId(Historique value, Integer id) { value.setIdHistorique(id); }

    public List<Historique> findByTicketIdTicketOrderByDateActionAsc(Integer ticketId) {
        return findAll().stream()
                .filter(value -> value.getTicket() != null
                        && ticketId.equals(value.getTicket().getIdTicket()))
                .sorted(Comparator.comparing(Historique::getDateAction,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    public List<Historique> search(
            Collection<Integer> serviceIds,
            Integer serviceId,
            Integer ticketId,
            String action,
            OffsetDateTime from,
            OffsetDateTime to) {
        return findAll().stream()
                .filter(value -> value.getTicket() != null
                        && value.getTicket().getFileAttente() != null
                        && value.getTicket().getFileAttente().getService() != null
                        && serviceIds.contains(value.getTicket().getFileAttente().getService().getIdService()))
                .filter(value -> serviceId == 0
                        || value.getTicket().getFileAttente().getService().getIdService().equals(serviceId))
                .filter(value -> ticketId == 0 || value.getTicket().getIdTicket().equals(ticketId))
                .filter(value -> action.isEmpty() || (value.getAction() != null
                        && value.getAction().equalsIgnoreCase(action)))
                .filter(value -> value.getDateAction() != null
                        && !value.getDateAction().isBefore(from)
                        && value.getDateAction().isBefore(to))
                .sorted(Comparator.comparing(Historique::getDateAction).reversed())
                .toList();
    }
}
