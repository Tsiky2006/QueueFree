package com.example.backend.repository;

import com.example.backend.model.Categorie;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class CategorieRepository extends FirestoreRepository<Categorie> {
    public CategorieRepository(FirestoreAccess firestore) {
        super(firestore, "categories");
    }

    @Override
    protected Categorie fromDocument(Map<String, Object> document) {
        Categorie categorie = new Categorie();
        categorie.setIdCategorie(integer(document, "id_categorie"));
        categorie.setNom(string(document, "nom"));
        categorie.setDescription(string(document, "description"));
        categorie.setIcone(string(document, "icone"));
        return categorie;
    }

    @Override
    protected Map<String, Object> toDocument(Categorie categorie) {
        Map<String, Object> document = new HashMap<>();
        put(document, "id_categorie", categorie.getIdCategorie());
        put(document, "nom", categorie.getNom());
        put(document, "description", categorie.getDescription());
        put(document, "icone", categorie.getIcone());
        return document;
    }

    @Override protected Integer getId(Categorie categorie) { return categorie.getIdCategorie(); }
    @Override protected void setId(Categorie categorie, Integer id) { categorie.setIdCategorie(id); }

    public Optional<Categorie> findByNomIgnoreCase(String nom) {
        return findAll().stream()
                .filter(categorie -> categorie.getNom() != null
                        && categorie.getNom().equalsIgnoreCase(nom))
                .findFirst();
    }
}
