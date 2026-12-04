package com.example.backend.model;

import java.time.OffsetDateTime;

public class Utilisateur {

    private Integer idUtilisateur;

    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String motDePasse;
    private String adresse;
    private String photo;

    private Role role;
    private Etablissement etablissement;

    private Boolean statut = true;
    private OffsetDateTime dateCreation;

    // Constructeur vide
    public Utilisateur() {
    }

    // Constructeur avec paramètres
    public Utilisateur(
            Integer idUtilisateur,
            String nom,
            String prenom,
            String email,
            String telephone,
            String motDePasse,
            String adresse,
            String photo,
            Role role,
            Etablissement etablissement,
            Boolean statut,
            OffsetDateTime dateCreation
    ) {
        this.idUtilisateur = idUtilisateur;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = telephone;
        this.motDePasse = motDePasse;
        this.adresse = adresse;
        this.photo = photo;
        this.role = role;
        this.etablissement = etablissement;
        this.statut = statut;
        this.dateCreation = dateCreation;
    }

    // Getters et Setters

    public Integer getIdUtilisateur() {
        return idUtilisateur;
    }

    public void setIdUtilisateur(Integer idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Etablissement getEtablissement() {
        return etablissement;
    }

    public void setEtablissement(Etablissement etablissement) {
        this.etablissement = etablissement;
    }

    public Boolean getStatut() {
        return statut;
    }

    public void setStatut(Boolean statut) {
        this.statut = statut;
    }

    public OffsetDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(OffsetDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
}