package com.example.backend.repository;

import com.example.backend.model.Role;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class RoleRepository extends FirestoreRepository<Role> {
    public RoleRepository(FirestoreAccess firestore) {
        super(firestore, "roles");
    }

    @Override
    protected Role fromDocument(Map<String, Object> document) {
        Role role = new Role();
        role.setIdRole(integer(document, "id_role"));
        role.setNom(string(document, "nom"));
        return role;
    }

    @Override
    protected Map<String, Object> toDocument(Role role) {
        Map<String, Object> document = new HashMap<>();
        put(document, "id_role", role.getIdRole());
        put(document, "nom", role.getNom());
        return document;
    }

    @Override protected Integer getId(Role role) { return role.getIdRole(); }
    @Override protected void setId(Role role, Integer id) { role.setIdRole(id); }

    public Optional<Role> findByNom(String nom) {
        return findAll().stream()
                .filter(role -> role.getNom() != null && role.getNom().equalsIgnoreCase(nom))
                .findFirst();
    }
}
