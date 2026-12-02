package com.example.backend.service;

import com.example.backend.dto.TicketDtos;
import com.example.backend.model.Notification;
import com.example.backend.model.Ticket;
import com.example.backend.repository.NotificationRepository;
import com.example.backend.web.ApiException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final ExpoPushService expoPushService;
    private final JdbcTemplate jdbcTemplate;
    private final Clock clock;
    private final boolean postgres;

    public NotificationService(
            NotificationRepository notificationRepository,
            ExpoPushService expoPushService,
            JdbcTemplate jdbcTemplate,
            DataSource dataSource,
            Clock clock) {
        this.notificationRepository = notificationRepository;
        this.expoPushService = expoPushService;
        this.jdbcTemplate = jdbcTemplate;
        this.clock = clock;
        this.postgres = isPostgres(dataSource);
    }

    public boolean notifyClient(
            Ticket ticket, String type, String titre, String message, Map<String, Object> data) {
        if (ticket == null || ticket.getClient() == null) {
            return false;
        }
        Integer idClient = ticket.getClient().getIdUtilisateur();
        int inserted = postgres
                ? jdbcTemplate.update("""
                        INSERT INTO notification (id_utilisateur, id_ticket, titre, message, type, date_creation, est_lue)
                        VALUES (?, ?, ?, ?, ?, ?, FALSE)
                        ON CONFLICT (id_ticket, type) DO NOTHING
                        """, idClient, ticket.getIdTicket(), titre, message, type, OffsetDateTime.now(clock))
                : jdbcTemplate.update("""
                        INSERT INTO notification (id_utilisateur, id_ticket, titre, message, type, date_creation, est_lue)
                        SELECT ?, ?, ?, ?, ?, ?, FALSE
                        WHERE NOT EXISTS (
                            SELECT 1 FROM notification WHERE id_ticket = ? AND type = ?
                        )
                        """, idClient, ticket.getIdTicket(), titre, message, type,
                        OffsetDateTime.now(clock), ticket.getIdTicket(), type);
        if (inserted > 0) {
            expoPushService.sendToUser(idClient, titre, message, data);
            return true;
        }
        return false;
    }

    private static boolean isPostgres(DataSource dataSource) {
        try (Connection connection = dataSource.getConnection()) {
            String product = connection.getMetaData().getDatabaseProductName();
            return product != null && product.toLowerCase(Locale.ROOT).contains("postgres");
        } catch (SQLException ex) {
            return false;
        }
    }

    public void rearmProximity(Integer idTicket) {
        jdbcTemplate.update("DELETE FROM notification WHERE id_ticket = ? AND type = ?",
                idTicket, Statuts.NOTIF_PROXIMITE);
    }

    @Transactional(readOnly = true)
    public List<TicketDtos.NotificationDto> list(Integer idUtilisateur) {
        return notificationRepository.findByUtilisateurIdUtilisateurOrderByDateCreationDesc(idUtilisateur)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public TicketDtos.NotificationDto markRead(Integer idUtilisateur, Integer idNotification) {
        Notification notification = notificationRepository
                .findByIdNotificationAndUtilisateurIdUtilisateur(idNotification, idUtilisateur)
                .orElseThrow(() -> ApiException.notFound("Notification introuvable"));
        notification.setEstLue(true);
        return toDto(notificationRepository.save(notification));
    }

    private TicketDtos.NotificationDto toDto(Notification notification) {
        return new TicketDtos.NotificationDto(
                notification.getIdNotification(),
                notification.getTicket().getIdTicket(),
                notification.getTitre(),
                notification.getMessage(),
                notification.getType(),
                notification.getDateCreation(),
                notification.getEstLue()
        );
    }
}
