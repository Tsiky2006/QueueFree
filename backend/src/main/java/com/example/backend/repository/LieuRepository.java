package com.example.backend.repository;

import com.example.backend.model.Lieu;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class LieuRepository extends FirestoreRepository<Lieu> {
    public LieuRepository(FirestoreAccess firestore) {
        super(firestore, "lieux");
    }

    @Override
    protected Lieu fromDocument(Map<String, Object> document) {
        Lieu lieu = new Lieu();
        lieu.setIdLieu(integer(document, "id_lieu"));
        lieu.setVille(string(document, "ville"));
        lieu.setQuartier(string(document, "quartier"));
        return lieu;
    }

    @Override
    protected Map<String, Object> toDocument(Lieu lieu) {
        Map<String, Object> document = new HashMap<>();
        put(document, "id_lieu", lieu.getIdLieu());
        put(document, "ville", lieu.getVille());
        put(document, "quartier", lieu.getQuartier());
        return document;
    }

    @Override protected Integer getId(Lieu lieu) { return lieu.getIdLieu(); }
    @Override protected void setId(Lieu lieu, Integer id) { lieu.setIdLieu(id); }

    public Optional<Lieu> findByVilleIgnoreCaseAndQuartierIgnoreCase(String ville, String quartier) {
        return findAll().stream()
                .filter(lieu -> lieu.getVille() != null && lieu.getQuartier() != null)
                .filter(lieu -> lieu.getVille().equalsIgnoreCase(ville)
                        && lieu.getQuartier().equalsIgnoreCase(quartier))
                .findFirst();
    }

    public List<Lieu> findByVilleIgnoreCaseOrderByQuartierAsc(String ville) {
        return findAll().stream()
                .filter(lieu -> lieu.getVille() != null && lieu.getVille().equalsIgnoreCase(ville))
                .sorted(Comparator.comparing(Lieu::getQuartier,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    public List<String> findVilles() {
        return findAll().stream()
                .map(Lieu::getVille)
                .filter(value -> value != null && !value.isBlank())
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    public List<String> findQuartiers(String ville) {
        return findAll().stream()
                .filter(lieu -> ville == null || ville.isBlank()
                        || (lieu.getVille() != null && lieu.getVille().equalsIgnoreCase(ville)))
                .map(Lieu::getQuartier)
                .filter(value -> value != null && !value.isBlank())
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }
}
