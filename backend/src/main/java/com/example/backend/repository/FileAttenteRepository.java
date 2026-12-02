package com.example.backend.repository;

import com.example.backend.model.FileAttente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface FileAttenteRepository extends JpaRepository<FileAttente, Integer> {
    Optional<FileAttente> findByServiceIdServiceAndDateFile(Integer idService, LocalDate dateFile);
    List<FileAttente> findByDateFileAndStatutIn(LocalDate dateFile, Collection<String> statuts);
    List<FileAttente> findByDateFile(LocalDate dateFile);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from FileAttente f where f.idFile = :id")
    Optional<FileAttente> findByIdForUpdate(@Param("id") Integer id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select f from FileAttente f
        where f.service.idService = :serviceId and f.dateFile = :dateFile
        """)
    Optional<FileAttente> findByServiceAndDateForUpdate(
            @Param("serviceId") Integer serviceId,
            @Param("dateFile") LocalDate dateFile);
}
