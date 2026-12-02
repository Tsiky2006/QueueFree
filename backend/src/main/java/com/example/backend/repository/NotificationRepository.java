package com.example.backend.repository;

import com.example.backend.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    List<Notification> findByUtilisateurIdUtilisateurOrderByDateCreationDesc(Integer idUtilisateur);
    Optional<Notification> findByIdNotificationAndUtilisateurIdUtilisateur(
            Integer idNotification, Integer idUtilisateur);

    @Modifying
    @Query("delete from Notification n where n.ticket.idTicket = :idTicket and n.type = :type")
    int deleteByTicketAndType(@Param("idTicket") Integer idTicket, @Param("type") String type);
}
