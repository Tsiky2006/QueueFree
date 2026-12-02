package com.example.backend.repository;

import com.example.backend.model.Service;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ServiceRepository extends JpaRepository<Service, Integer> {
    List<Service> findByEtablissementIdEtablissementOrderByNomAsc(Integer idEtablissement);
    List<Service> findByEtablissementIdEtablissementAndStatutTrueOrderByNomAsc(Integer idEtablissement);
    List<Service> findByIdServiceInAndStatutTrueOrderByNomAsc(Collection<Integer> ids);
    Optional<Service> findByIdServiceAndEtablissementIdEtablissement(Integer idService, Integer idEtablissement);
    boolean existsByEtablissementIdEtablissementAndNomIgnoreCase(Integer idEtablissement, String nom);
    boolean existsByEtablissementIdEtablissementAndNomIgnoreCaseAndIdServiceNot(
            Integer idEtablissement, String nom, Integer idService);
    boolean existsByEtablissementIdEtablissementAndPrefixeTicketIgnoreCase(Integer idEtablissement, String prefixe);
    boolean existsByEtablissementIdEtablissementAndPrefixeTicketIgnoreCaseAndIdServiceNot(
            Integer idEtablissement, String prefixe, Integer idService);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Service s where s.idService = :id")
    Optional<Service> findByIdForUpdate(@Param("id") Integer id);
}
