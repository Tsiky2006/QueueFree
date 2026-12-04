package com.example.backend.repository;

import com.example.backend.model.Notification;
import com.example.backend.repository.TicketRepository;
import com.example.backend.repository.UtilisateurRepository;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Repository
public class NotificationRepository extends FirestoreRepository<Notification> {
    private final UtilisateurRepository utilisateurs;
    private final TicketRepository tickets;

    public NotificationRepository(
            FirestoreAccess firestore,
            UtilisateurRepository utilisateurs,
            TicketRepository tickets) {
        super(firestore, "notifications");
        this.utilisateurs = utilisateurs;
        this.tickets = tickets;
    }

    @Override
    protected Notification fromDocument(Map<String, Object> document) {
        Notification notification = new Notification();
        notification.setIdNotification(integer(document, "id_notification"));
        Integer userId = integer(document, "id_utilisateur");
        notification.setUtilisateur(userId == null ? null : utilisateurs.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Utilisateur introuvable: " + userId)));
        Integer ticketId = integer(document, "id_ticket");
        notification.setTicket(ticketId == null ? null : tickets.findById(ticketId)
                .orElseThrow(() -> new IllegalStateException("Ticket introuvable: " + ticketId)));
        notification.setTitre(string(document, "titre"));
        notification.setMessage(string(document, "message"));
        notification.setType(string(document, "type"));
        notification.setDateCreation(offsetDateTime(document, "date_creation"));
        notification.setEstLue(bool(document, "est_lue"));
        return notification;
    }

    @Override
    protected Map<String, Object> toDocument(Notification notification) {
        Map<String, Object> document = new HashMap<>();
        put(document, "id_notification", notification.getIdNotification());
        put(document, "id_utilisateur", notification.getUtilisateur() == null
                ? null : notification.getUtilisateur().getIdUtilisateur());
        put(document, "id_ticket", notification.getTicket() == null
                ? null : notification.getTicket().getIdTicket());
        put(document, "titre", notification.getTitre());
        put(document, "message", notification.getMessage());
        put(document, "type", notification.getType());
        put(document, "date_creation", notification.getDateCreation() == null
                ? null : notification.getDateCreation().toString());
        put(document, "est_lue", notification.getEstLue());
        return document;
    }

    @Override protected Integer getId(Notification value) { return value.getIdNotification(); }
    @Override protected void setId(Notification value, Integer id) { value.setIdNotification(id); }

    public List<Notification> findByUtilisateurIdUtilisateurOrderByDateCreationDesc(Integer userId) {
        return findAll().stream()
                .filter(value -> value.getUtilisateur() != null
                        && userId.equals(value.getUtilisateur().getIdUtilisateur()))
                .sorted(Comparator.comparing(Notification::getDateCreation,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    public Optional<Notification> findByIdNotificationAndUtilisateurIdUtilisateur(
            Integer notificationId, Integer userId) {
        return findById(notificationId).filter(value -> value.getUtilisateur() != null
                && userId.equals(value.getUtilisateur().getIdUtilisateur()));
    }

    public boolean saveIfAbsent(Notification notification) {
        return firestore.inTransaction(() -> {
            String key = deduplicationKey(notification);
            if (firestore.get("notification_keys", key) != null) {
                return false;
            }
            Optional<Notification> existing = findAll().stream()
                    .filter(notificationRecord -> sameTicketAndType(notificationRecord, notification))
                    .findFirst();
            if (existing.isPresent()) {
                firestore.set("notification_keys", key,
                        Map.of("id_notification", existing.get().getIdNotification()));
                return false;
            }
            save(notification);
            firestore.set("notification_keys", key,
                    Map.of("id_notification", notification.getIdNotification()));
            return true;
        });
    }

    public int deleteByTicketAndType(Integer ticketId, String type) {
        return firestore.inTransaction(() -> {
            List<Notification> matches = findAll().stream()
                    .filter(value -> value.getTicket() != null
                            && ticketId.equals(value.getTicket().getIdTicket()))
                    .filter(value -> type.equals(value.getType()))
                    .toList();
            for (Notification notification : matches) {
                deleteById(notification.getIdNotification());
            }
            firestore.delete("notification_keys", deduplicationKey(ticketId, type));
            return matches.size();
        });
    }

    private static String deduplicationKey(Notification notification) {
        return deduplicationKey(notification.getTicket().getIdTicket(), notification.getType());
    }

    private static String deduplicationKey(Integer ticketId, String type) {
        String value = ticketId + "_" + type;
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static boolean sameTicketAndType(Notification left, Notification right) {
        return left.getTicket() != null && right.getTicket() != null
                && left.getTicket().getIdTicket().equals(right.getTicket().getIdTicket())
                && left.getType() != null && left.getType().equals(right.getType());
    }
}
