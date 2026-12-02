package com.example.backend.repository;

import com.example.backend.model.Historique;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;

public interface HistoriqueRepository extends JpaRepository<Historique, Integer> {
    List<Historique> findByTicketIdTicketOrderByDateActionAsc(Integer idTicket);

    @Query("""
        select h from Historique h
        where h.ticket.fileAttente.service.idService in :serviceIds
          and (:serviceId = 0 or h.ticket.fileAttente.service.idService = :serviceId)
          and (:ticketId = 0 or h.ticket.idTicket = :ticketId)
          and (:action = '' or lower(h.action) = lower(:action))
          and h.dateAction >= :from
          and h.dateAction < :to
        order by h.dateAction desc
        """)
    List<Historique> search(
            @Param("serviceIds") Collection<Integer> serviceIds,
            @Param("serviceId") Integer serviceId,
            @Param("ticketId") Integer ticketId,
            @Param("action") String action,
            @Param("from") OffsetDateTime from,
            @Param("to") OffsetDateTime to);
}
