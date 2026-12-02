package com.example.backend.model;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "appareil", uniqueConstraints = @UniqueConstraint(
    name = "uq_appareil_token", columnNames = "token_push"))
public class Appareil {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_appareil")
    private Integer idAppareil;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    @Column(name = "token_push", nullable = false, length = 255)
    private String tokenPush;

    @Column(name = "plateforme", length = 20)
    private String plateforme;

    @Column(name = "actif", nullable = false)
    private Boolean actif = true;

    @Column(name = "date_creation", nullable = false)
    private OffsetDateTime dateCreation;

    @Column(name = "derniere_utilisation", nullable = false)
    private OffsetDateTime derniereUtilisation;

    public Appareil() {}

    public Integer getIdAppareil() { return idAppareil; }
    public void setIdAppareil(Integer idAppareil) { this.idAppareil = idAppareil; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }
    public String getTokenPush() { return tokenPush; }
    public void setTokenPush(String tokenPush) { this.tokenPush = tokenPush; }
    public String getPlateforme() { return plateforme; }
    public void setPlateforme(String plateforme) { this.plateforme = plateforme; }
    public Boolean getActif() { return actif; }
    public void setActif(Boolean actif) { this.actif = actif; }
    public OffsetDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(OffsetDateTime dateCreation) { this.dateCreation = dateCreation; }
    public OffsetDateTime getDerniereUtilisation() { return derniereUtilisation; }
    public void setDerniereUtilisation(OffsetDateTime derniereUtilisation) { this.derniereUtilisation = derniereUtilisation; }
}
