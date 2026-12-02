package com.example.backend.model;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "historique")
public class Historique {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historique")
    private Integer idHistorique;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ticket", nullable = false)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_utilisateur")
    private Utilisateur utilisateur;

    @Column(name = "ancien_statut", length = 30)
    private String ancienStatut;
    @Column(name = "nouveau_statut", length = 30)
    private String nouveauStatut;
    @Column(name = "action", nullable = false, length = 50)
    private String action;
    @Column(name = "date_action", nullable = false)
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
