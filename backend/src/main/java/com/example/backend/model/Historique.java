package com.example.backend.model;

import java.time.OffsetDateTime;


public class Historique {

    private Integer idHistorique;


    private Ticket ticket;


    private Utilisateur utilisateur;

    private String ancienStatut;
    private String nouveauStatut;
    private String action;
    private OffsetDateTime dateAction;

    public Historique() {}
    public Integer getIdHistorique() { return idHistorique; }
    public void setIdHistorique(Integer idHistorique) { this.idHistorique = idHistorique; }
    public Ticket getTicket() { return ticket; }
    public void setTicket(Ticket ticket) { this.ticket = ticket; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }
    public String getAncienStatut() { return ancienStatut; }
    public void setAncienStatut(String ancienStatut) { this.ancienStatut = ancienStatut; }
    public String getNouveauStatut() { return nouveauStatut; }
    public void setNouveauStatut(String nouveauStatut) { this.nouveauStatut = nouveauStatut; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public OffsetDateTime getDateAction() { return dateAction; }
    public void setDateAction(OffsetDateTime dateAction) { this.dateAction = dateAction; }
}
