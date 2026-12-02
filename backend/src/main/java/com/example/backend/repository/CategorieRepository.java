package com.example.backend.repository;

import com.example.backend.model.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategorieRepository extends JpaRepository<Categorie, Integer> {
    Optional<Categorie> findByNomIgnoreCase(String nom);
}
