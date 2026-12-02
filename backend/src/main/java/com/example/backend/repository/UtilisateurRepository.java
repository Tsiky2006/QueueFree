package com.example.backend.repository;

import com.example.backend.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Integer> {
    Optional<Utilisateur> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    List<Utilisateur> findByRoleNomOrderByNomAsc(String nom);
    List<Utilisateur> findByEtablissementIdEtablissementAndRoleNomOrderByNomAsc(Integer idEtablissement, String nom);
    Optional<Utilisateur> findByIdUtilisateurAndEtablissementIdEtablissement(Integer idUtilisateur, Integer idEtablissement);
}
