package com.example.backend.repository;

import com.example.backend.model.Lieu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LieuRepository extends JpaRepository<Lieu, Integer> {
    Optional<Lieu> findByVilleIgnoreCaseAndQuartierIgnoreCase(String ville, String quartier);
    List<Lieu> findByVilleIgnoreCaseOrderByQuartierAsc(String ville);

    @Query("select distinct l.ville from Lieu l order by l.ville")
    List<String> findVilles();

    @Query("""
        select distinct l.quartier from Lieu l
        where (:ville = '' or lower(l.ville) = lower(:ville))
        order by l.quartier
        """)
    List<String> findQuartiers(@Param("ville") String ville);
}
