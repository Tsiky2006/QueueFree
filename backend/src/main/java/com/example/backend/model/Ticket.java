package com.example.backend.model;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "ticket", uniqueConstraints = {
    @UniqueConstraint(name = "uq_numero_ticket", columnNames = {"id_file", "numero"}),
    @UniqueConstraint(name = "uq_ordre_ticket", columnNames = {"id_file", "ordre_passage"})
})
public class Ticket {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ticket")
    private Integer idTicket;

    @Column(name = "numero", nullable = false, length = 20)
    private String numero;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_client")
    private Utilisateur client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_file", nullable = false)
    private FileAttente fileAttente;

    @Column(name = "ordre_passage", nullable = false)
    private Integer ordrePassage;
    @Column(name = "statut", nullable = false, length = 30)
    private String statut = "EN_ATTENTE";

    @Column(name = "date_creation", nullable = false)
    private OffsetDateTime dateCreation;
    @Column(name = "heure_appel")
    private OffsetDateTime heureAppel;
    @Column(name = "heure_debut")
    private OffsetDateTime heureDebut;
    @Column(name = "heure_fin")
    private OffsetDateTime heureFin;
    @Column(name = "heure_expiration")
    private OffsetDateTime heureExpiration;
    @Column(name = "heure_report")
    private OffsetDateTime heureReport;

    @Column(name = "nombre_reports", nullable = false)
    private Integer nombreReports = 0;
    @Column(name = "temps_deplacement", nullable = false)
    private Integer tempsDeplacement = 0;
    @Column(name = "origine", nullable = false, length = 20)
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
