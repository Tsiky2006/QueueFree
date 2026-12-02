package com.example.backend.repository;

import com.example.backend.model.Affectation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AffectationRepository extends JpaRepository<Affectation, Integer> {
    List<Affectation> findByResponsableIdUtilisateurAndStatutTrue(Integer idResponsable);
    List<Affectation> findByServiceIdServiceAndStatutTrue(Integer idService);
    List<Affectation> findByServiceEtablissementIdEtablissementOrderByResponsableNomAsc(Integer idEtablissement);
    Optional<Affectation> findByResponsableIdUtilisateurAndServiceIdService(
            Integer idResponsable, Integer idService);
    boolean existsByResponsableIdUtilisateurAndServiceIdServiceAndStatutTrue(
            Integer idResponsable, Integer idService);
}
