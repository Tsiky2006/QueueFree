package com.example.backend.repository;

import com.example.backend.model.Categorie;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Repository
public class FirestoreCategorieRepository {

    private final Firestore firestore;

    public FirestoreCategorieRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    public List<Categorie> findAll() {

        List<Categorie> categories = new ArrayList<>();

        try {

            List<QueryDocumentSnapshot> documents =
                    firestore.collection("categories")
                            .orderBy("nom")
                            .get()
                            .get()
                            .getDocuments();

            for (QueryDocumentSnapshot document : documents) {

                Categorie categorie = new Categorie();

                categorie.setIdCategorie(
                    document.getLong("id_categorie").intValue()
                );

                categorie.setNom(
                    document.getString("nom")
                );

                categorie.setDescription(
                    document.getString("description")
                );

                categorie.setIcone(
                    document.getString("icone")
                );

                categories.add(categorie);
            }

            return categories;

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                "Lecture Firebase interrompue", e
            );

        } catch (ExecutionException e) {

            throw new IllegalStateException(
                "Erreur de lecture des categories Firebase", e
            );
        }
    }
}