package com.example.backend.repository;

import com.example.backend.model.Etablissement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface EtablissementRepository extends JpaRepository<Etablissement, Integer>,
        JpaSpecificationExecutor<Etablissement> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Etablissement e where e.idEtablissement = :id")
    Optional<Etablissement> findByIdForUpdate(@Param("id") Integer id);
}
