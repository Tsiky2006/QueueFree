package com.example.backend.service;

import com.example.backend.dto.TicketDtos;
import com.example.backend.model.Notification;
import com.example.backend.model.Ticket;
import com.example.backend.model.Utilisateur;
import com.example.backend.repository.FirestoreAccess;
import com.example.backend.repository.NotificationRepository;
import com.example.backend.web.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final ExpoPushService expoPushService;
    private final FirestoreAccess firestore;
    private final Clock clock;

    public NotificationService(
            NotificationRepository notificationRepository,
            ExpoPushService expoPushService,
            FirestoreAccess firestore,
            Clock clock) {
        this.notificationRepository = notificationRepository;
        this.expoPushService = expoPushService;
        this.firestore = firestore;
        this.clock = clock;
    }

    public boolean notifyClient(
            Ticket ticket, String type, String titre, String message, Map<String, Object> data) {
        if (ticket == null || ticket.getClient() == null) {
            return false;
        }
        Notification notification = new Notification();
        notification.setUtilisateur(ticket.getClient());
        notification.setTicket(ticket);
        notification.setTitre(titre);
        notification.setMessage(message);
        notification.setType(type);
        notification.setDateCreation(OffsetDateTime.now(clock));
        notification.setEstLue(false);
        if (firestore.isInTransaction()) {
            firestore.afterCommit(() -> persistAndNotify(
                    notification, ticket.getClient(), titre, message, data));
            return true;
        }
        return persistAndNotify(notification, ticket.getClient(), titre, message, data);
    }

    public void rearmProximity(Integer idTicket) {
        if (firestore.isInTransaction()) {
            firestore.afterCommit(() -> notificationRepository.deleteByTicketAndType(
                    idTicket, Statuts.NOTIF_PROXIMITE));
        } else {
            notificationRepository.deleteByTicketAndType(idTicket, Statuts.NOTIF_PROXIMITE);
        }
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

    private boolean persistAndNotify(
            Notification notification,
            Utilisateur client,
            String titre,
            String message,
            Map<String, Object> data) {
        if (!notificationRepository.saveIfAbsent(notification)) {
            return false;
        }
        expoPushService.sendToUser(client.getIdUtilisateur(), titre, message, data);
        return true;
    }
}
