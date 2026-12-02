package com.example.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "role")
public class Role {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_role")
    private Integer idRole;

    @Column(name = "nom", nullable = false, unique = true, length = 50)
    private String nom;

    public Role() {}
    public Integer getIdRole() { return idRole; }
    public void setIdRole(Integer idRole) { this.idRole = idRole; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
}
