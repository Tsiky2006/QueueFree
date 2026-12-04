package com.example.backend.repository;

import com.example.backend.model.Etablissement;
import com.example.backend.model.Role;
import com.example.backend.model.Utilisateur;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class UtilisateurRepository extends FirestoreRepository<Utilisateur> {
    private final RoleRepository roles;
    private final EtablissementRepository etablissements;

    public UtilisateurRepository(
            FirestoreAccess firestore,
            RoleRepository roles,
            EtablissementRepository etablissements) {
        super(firestore, "utilisateurs");
        this.roles = roles;
        this.etablissements = etablissements;
    }

    @Override
    protected Utilisateur fromDocument(Map<String, Object> document) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setIdUtilisateur(integer(document, "id_utilisateur"));
        utilisateur.setNom(string(document, "nom"));
        utilisateur.setPrenom(string(document, "prenom"));
        utilisateur.setEmail(string(document, "email"));
        utilisateur.setTelephone(string(document, "telephone"));
        utilisateur.setMotDePasse(string(document, "mot_de_passe"));
        utilisateur.setAdresse(string(document, "adresse"));
        utilisateur.setPhoto(string(document, "photo"));
        Integer roleId = integer(document, "id_role");
        utilisateur.setRole(roleId == null ? null : roles.findById(roleId)
                .orElseThrow(() -> new IllegalStateException("Role introuvable: " + roleId)));
        Integer establishmentId = integer(document, "id_etablissement");
        utilisateur.setEtablissement(establishmentId == null ? null : etablissements.findById(establishmentId)
                .orElseThrow(() -> new IllegalStateException(
                        "Etablissement introuvable: " + establishmentId)));
        utilisateur.setStatut(bool(document, "statut"));
        utilisateur.setDateCreation(offsetDateTime(document, "date_creation"));
        return utilisateur;
    }

    @Override
    protected Map<String, Object> toDocument(Utilisateur utilisateur) {
        Map<String, Object> document = new HashMap<>();
        put(document, "id_utilisateur", utilisateur.getIdUtilisateur());
        put(document, "nom", utilisateur.getNom());
        put(document, "prenom", utilisateur.getPrenom());
        put(document, "email", utilisateur.getEmail());
        put(document, "telephone", utilisateur.getTelephone());
        put(document, "mot_de_passe", utilisateur.getMotDePasse());
        put(document, "adresse", utilisateur.getAdresse());
        put(document, "photo", utilisateur.getPhoto());
        put(document, "id_role", utilisateur.getRole() == null ? null : utilisateur.getRole().getIdRole());
        put(document, "id_etablissement", utilisateur.getEtablissement() == null
                ? null : utilisateur.getEtablissement().getIdEtablissement());
        put(document, "statut", utilisateur.getStatut());
        put(document, "date_creation", utilisateur.getDateCreation() == null
                ? null : utilisateur.getDateCreation().toString());
        return document;
    }

    @Override protected Integer getId(Utilisateur value) { return value.getIdUtilisateur(); }
    @Override protected void setId(Utilisateur value, Integer id) { value.setIdUtilisateur(id); }

    public Optional<Utilisateur> findByEmailIgnoreCase(String email) {
        return findAll().stream()
                .filter(user -> user.getEmail() != null && user.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    public boolean existsByEmailIgnoreCase(String email) {
        return findByEmailIgnoreCase(email).isPresent();
    }

    public List<Utilisateur> findByRoleNomOrderByNomAsc(String name) {
        return findAll().stream()
                .filter(user -> user.getRole() != null && user.getRole().getNom() != null
                        && user.getRole().getNom().equalsIgnoreCase(name))
                .sorted(Comparator.comparing(Utilisateur::getNom,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    public List<Utilisateur> findByEtablissementIdEtablissementAndRoleNomOrderByNomAsc(
            Integer establishmentId, String name) {
        return findByRoleNomOrderByNomAsc(name).stream()
                .filter(user -> user.getEtablissement() != null
                        && establishmentId.equals(user.getEtablissement().getIdEtablissement()))
                .toList();
    }

    public Optional<Utilisateur> findByIdUtilisateurAndEtablissementIdEtablissement(
            Integer userId, Integer establishmentId) {
        return findById(userId).filter(user -> user.getEtablissement() != null
                && establishmentId.equals(user.getEtablissement().getIdEtablissement()));
    }
}
