package com.example.backend.model;

import java.time.OffsetDateTime;

public class Ticket {
    private Integer idTicket;

    private String numero;

    private Utilisateur client;

    private FileAttente fileAttente;

    private Integer ordrePassage;
    private String statut = "EN_ATTENTE";

    private OffsetDateTime dateCreation;
    private OffsetDateTime heureAppel;
    private OffsetDateTime heureDebut;
    private OffsetDateTime heureFin;
    private OffsetDateTime heureExpiration;
    private OffsetDateTime heureReport;

    private Integer nombreReports = 0;
    private Integer tempsDeplacement = 0;
    private String origine = "MOBILE";

    public Ticket() {}
    public Integer getIdTicket() { return idTicket; }
    public void setIdTicket(Integer idTicket) { this.idTicket = idTicket; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public Utilisateur getClient() { return client; }
    public void setClient(Utilisateur client) { this.client = client; }
    public FileAttente getFileAttente() { return fileAttente; }
    public void setFileAttente(FileAttente fileAttente) { this.fileAttente = fileAttente; }
    public Integer getOrdrePassage() { return ordrePassage; }
    public void setOrdrePassage(Integer ordrePassage) { this.ordrePassage = ordrePassage; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public OffsetDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(OffsetDateTime dateCreation) { this.dateCreation = dateCreation; }
    public OffsetDateTime getHeureAppel() { return heureAppel; }
    public void setHeureAppel(OffsetDateTime heureAppel) { this.heureAppel = heureAppel; }
    public OffsetDateTime getHeureDebut() { return heureDebut; }
    public void setHeureDebut(OffsetDateTime heureDebut) { this.heureDebut = heureDebut; }
    public OffsetDateTime getHeureFin() { return heureFin; }
    public void setHeureFin(OffsetDateTime heureFin) { this.heureFin = heureFin; }
    public OffsetDateTime getHeureExpiration() { return heureExpiration; }
    public void setHeureExpiration(OffsetDateTime heureExpiration) { this.heureExpiration = heureExpiration; }
    public OffsetDateTime getHeureReport() { return heureReport; }
    public void setHeureReport(OffsetDateTime heureReport) { this.heureReport = heureReport; }
    public Integer getNombreReports() { return nombreReports; }
    public void setNombreReports(Integer nombreReports) { this.nombreReports = nombreReports; }
    public Integer getTempsDeplacement() { return tempsDeplacement; }
    public void setTempsDeplacement(Integer tempsDeplacement) { this.tempsDeplacement = tempsDeplacement; }
    public String getOrigine() { return origine; }
    public void setOrigine(String origine) { this.origine = origine; }
}
