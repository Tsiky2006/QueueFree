package com.example.backend.model;

import jakarta.persistence.*;

import java.time.LocalTime;

@Entity
@Table(name = "etablissement")
public class Etablissement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_etablissement")
    private Integer idEtablissement;

    @Column(name = "nom", nullable = false, length = 150)
    private String nom;
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    @Column(name = "adresse", nullable = false, length = 255)
    private String adresse;
    @Column(name = "telephone", length = 20)
    private String telephone;
    @Column(name = "logo", length = 255)
    private String logo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categorie", nullable = false)
    private Categorie categorie;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_lieu", nullable = false)
    private Lieu lieu;

    @Column(name = "heure_ouverture", nullable = false)
    private LocalTime heureOuverture;
    @Column(name = "heure_fermeture", nullable = false)
    private LocalTime heureFermeture;
    @Column(name = "statut", nullable = false)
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
