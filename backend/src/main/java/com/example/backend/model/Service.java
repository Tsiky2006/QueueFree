package com.example.backend.model;

import java.time.LocalTime;

public class Service {
    private Integer idService;

    private String nom;
    private String description;

    private Etablissement etablissement;

    private Integer dureeMoyenne;
    private LocalTime heureOuverture;
    private LocalTime heureFermeture;
    private String prefixeTicket;
    private Boolean statut = true;

    public Service() {}
    public Integer getIdService() { return idService; }
    public void setIdService(Integer idService) { this.idService = idService; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Etablissement getEtablissement() { return etablissement; }
    public void setEtablissement(Etablissement etablissement) { this.etablissement = etablissement; }
    public Integer getDureeMoyenne() { return dureeMoyenne; }
    public void setDureeMoyenne(Integer dureeMoyenne) { this.dureeMoyenne = dureeMoyenne; }
    public LocalTime getHeureOuverture() { return heureOuverture; }
    public void setHeureOuverture(LocalTime heureOuverture) { this.heureOuverture = heureOuverture; }
    public LocalTime getHeureFermeture() { return heureFermeture; }
    public void setHeureFermeture(LocalTime heureFermeture) { this.heureFermeture = heureFermeture; }
    public String getPrefixeTicket() { return prefixeTicket; }
    public void setPrefixeTicket(String prefixeTicket) { this.prefixeTicket = prefixeTicket; }
    public Boolean getStatut() { return statut; }
    public void setStatut(Boolean statut) { this.statut = statut; }
}
