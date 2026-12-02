package com.example.backend.repository;

import com.example.backend.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {
    Optional<Ticket> findFirstByClientIdUtilisateurAndStatutInOrderByDateCreationDesc(
            Integer idClient, Collection<String> statuts);
    boolean existsByClientIdUtilisateurAndStatutIn(Integer idClient, Collection<String> statuts);
    List<Ticket> findByClientIdUtilisateurOrderByDateCreationDesc(Integer idClient);
    List<Ticket> findByFileAttenteIdFileOrderByOrdrePassageAsc(Integer idFile);
    List<Ticket> findByFileAttenteIdFileAndStatutOrderByOrdrePassageAsc(Integer idFile, String statut);
    List<Ticket> findByFileAttenteIdFileAndStatutInOrderByOrdrePassageAsc(
            Integer idFile, Collection<String> statuts);
    boolean existsByFileAttenteIdFileAndStatutIn(Integer idFile, Collection<String> statuts);
    long countByFileAttenteIdFileAndStatutIn(Integer idFile, Collection<String> statuts);
    List<Ticket> findByStatutAndHeureExpirationLessThanEqual(String statut, OffsetDateTime limite);
    List<Ticket> findByStatutInAndFileAttenteDateFile(Collection<String> statuts, java.time.LocalDate dateFile);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Ticket t where t.idTicket = :id")
    Optional<Ticket> findByIdForUpdate(@Param("id") Integer id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select t from Ticket t
        where t.fileAttente.idFile = :idFile and t.statut = 'EN_ATTENTE'
        order by t.ordrePassage asc
        """)
    List<Ticket> findWaitingForUpdate(@Param("idFile") Integer idFile);

    @Query("""
        select t from Ticket t
        where t.fileAttente.service.idService in :serviceIds
          and t.dateCreation >= :from
          and t.dateCreation < :to
        order by t.dateCreation desc
        """)
    List<Ticket> findForStats(
            @Param("serviceIds") Collection<Integer> serviceIds,
            @Param("from") OffsetDateTime from,
            @Param("to") OffsetDateTime to);
}
