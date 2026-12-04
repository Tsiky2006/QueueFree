package com.example.backend.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;


public class FileAttente {

    private Integer idFile;

    private Service service;

    private LocalDate dateFile;
    private OffsetDateTime heureOuverture;
    private OffsetDateTime heureFermeture;
    private Integer dernierNumero = 0;
    private Integer dernierOrdre = 0;
    private String statut = "FERMEE";
    private Boolean fermetureManuelle = false;

    public FileAttente() {}
    public Integer getIdFile() { return idFile; }
    public void setIdFile(Integer idFile) { this.idFile = idFile; }
    public Service getService() { return service; }
    public void setService(Service service) { this.service = service; }
    public LocalDate getDateFile() { return dateFile; }
    public void setDateFile(LocalDate dateFile) { this.dateFile = dateFile; }
    public OffsetDateTime getHeureOuverture() { return heureOuverture; }
    public void setHeureOuverture(OffsetDateTime heureOuverture) { this.heureOuverture = heureOuverture; }
    public OffsetDateTime getHeureFermeture() { return heureFermeture; }
    public void setHeureFermeture(OffsetDateTime heureFermeture) { this.heureFermeture = heureFermeture; }
    public Integer getDernierNumero() { return dernierNumero; }
    public void setDernierNumero(Integer dernierNumero) { this.dernierNumero = dernierNumero; }
    public Integer getDernierOrdre() { return dernierOrdre; }
    public void setDernierOrdre(Integer dernierOrdre) { this.dernierOrdre = dernierOrdre; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public Boolean getFermetureManuelle() { return fermetureManuelle; }
    public void setFermetureManuelle(Boolean fermetureManuelle) { this.fermetureManuelle = fermetureManuelle; }
}
