package com.example.backend.repository;

import com.example.backend.model.Categorie;
import com.example.backend.model.Etablissement;
import com.example.backend.model.Lieu;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class EtablissementRepository extends FirestoreRepository<Etablissement> {
    private final CategorieRepository categories;
    private final LieuRepository lieux;

    public EtablissementRepository(
            FirestoreAccess firestore,
            CategorieRepository categories,
            LieuRepository lieux) {
        super(firestore, "etablissements");
        this.categories = categories;
        this.lieux = lieux;
    }

    @Override
    protected Etablissement fromDocument(Map<String, Object> document) {
        Etablissement etablissement = new Etablissement();
        etablissement.setIdEtablissement(integer(document, "id_etablissement"));
        etablissement.setNom(string(document, "nom"));
        etablissement.setDescription(string(document, "description"));
        etablissement.setAdresse(string(document, "adresse"));
        etablissement.setTelephone(string(document, "telephone"));
        etablissement.setLogo(string(document, "logo"));
        etablissement.setCategorie(reference(categories, integer(document, "id_categorie"), "categorie"));
        etablissement.setLieu(reference(lieux, integer(document, "id_lieu"), "lieu"));
        etablissement.setHeureOuverture(localTime(document, "heure_ouverture"));
        etablissement.setHeureFermeture(localTime(document, "heure_fermeture"));
        etablissement.setStatut(bool(document, "statut"));
        return etablissement;
    }

    @Override
    protected Map<String, Object> toDocument(Etablissement etablissement) {
        Map<String, Object> document = new HashMap<>();
        put(document, "id_etablissement", etablissement.getIdEtablissement());
        put(document, "nom", etablissement.getNom());
        put(document, "description", etablissement.getDescription());
        put(document, "adresse", etablissement.getAdresse());
        put(document, "telephone", etablissement.getTelephone());
        put(document, "logo", etablissement.getLogo());
        put(document, "id_categorie", etablissement.getCategorie() == null
                ? null : etablissement.getCategorie().getIdCategorie());
        put(document, "id_lieu", etablissement.getLieu() == null
                ? null : etablissement.getLieu().getIdLieu());
        put(document, "heure_ouverture", etablissement.getHeureOuverture() == null
                ? null : etablissement.getHeureOuverture().toString());
        put(document, "heure_fermeture", etablissement.getHeureFermeture() == null
                ? null : etablissement.getHeureFermeture().toString());
        put(document, "statut", etablissement.getStatut());
        return document;
    }

    @Override protected Integer getId(Etablissement value) { return value.getIdEtablissement(); }
    @Override protected void setId(Etablissement value, Integer id) { value.setIdEtablissement(id); }

    public Optional<Etablissement> findByIdForUpdate(Integer id) {
        return findById(id);
    }

    private static <T> T reference(FirestoreRepository<T> repository, Integer id, String label) {
        if (id == null) {
            return null;
        }
        return repository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Reference " + label + " introuvable: " + id));
    }
}
