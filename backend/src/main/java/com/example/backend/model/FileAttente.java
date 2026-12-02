package com.example.backend.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "file_attente", uniqueConstraints = @UniqueConstraint(
    name = "uq_file_journaliere", columnNames = {"id_service", "date_file"}))
public class FileAttente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_file")
    private Integer idFile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_service", nullable = false)
    private Service service;

    @Column(name = "date_file", nullable = false)
    private LocalDate dateFile;
    @Column(name = "heure_ouverture")
    private OffsetDateTime heureOuverture;
    @Column(name = "heure_fermeture")
    private OffsetDateTime heureFermeture;
    @Column(name = "dernier_numero", nullable = false)
    private Integer dernierNumero = 0;
    @Column(name = "dernier_ordre", nullable = false)
    private Integer dernierOrdre = 0;
    @Column(name = "statut", nullable = false, length = 30)
    private String statut = "FERMEE";
    @Column(name = "fermeture_manuelle", nullable = false)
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
