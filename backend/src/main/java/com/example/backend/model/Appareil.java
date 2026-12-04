package com.example.backend.model;

import java.time.OffsetDateTime;


public class Appareil {

    private Integer idAppareil;


    private Utilisateur utilisateur;

    private String tokenPush;

    private String plateforme;

    private Boolean actif = true;

    private OffsetDateTime dateCreation;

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
