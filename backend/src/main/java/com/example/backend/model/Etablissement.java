package com.example.backend.model;

import java.time.LocalTime;


public class Etablissement {

    private Integer idEtablissement;

    private String nom;
    private String description;
    private String adresse;
    private String telephone;
    private String logo;
    private Categorie categorie;
    private Lieu lieu;

    private LocalTime heureOuverture;
    private LocalTime heureFermeture;
    private Boolean statut = true;

    public Etablissement() {}
    public Integer getIdEtablissement() { return idEtablissement; }
    public void setIdEtablissement(Integer idEtablissement) { this.idEtablissement = idEtablissement; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getLogo() { return logo; }
    public void setLogo(String logo) { this.logo = logo; }
    public Categorie getCategorie() { return categorie; }
    public void setCategorie(Categorie categorie) { this.categorie = categorie; }
    public Lieu getLieu() { return lieu; }
    public void setLieu(Lieu lieu) { this.lieu = lieu; }
    public LocalTime getHeureOuverture() { return heureOuverture; }
    public void setHeureOuverture(LocalTime heureOuverture) { this.heureOuverture = heureOuverture; }
    public LocalTime getHeureFermeture() { return heureFermeture; }
    public void setHeureFermeture(LocalTime heureFermeture) { this.heureFermeture = heureFermeture; }
    public Boolean getStatut() { return statut; }
    public void setStatut(Boolean statut) { this.statut = statut; }
}
