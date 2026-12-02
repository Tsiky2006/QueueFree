package com.example.backend.model;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "affectation", uniqueConstraints = @UniqueConstraint(
    name = "uq_affectation", columnNames = {"id_responsable", "id_service"}))
public class Affectation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_affectation")
    private Integer idAffectation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_responsable", nullable = false)
    private Utilisateur responsable;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_service", nullable = false)
    private Service service;

    @Column(name = "date_affectation", nullable = false)
    private OffsetDateTime dateAffectation;
    @Column(name = "statut", nullable = false)
    private Boolean statut = true;

    public Affectation() {}
    public Integer getIdAffectation() { return idAffectation; }
    public void setIdAffectation(Integer idAffectation) { this.idAffectation = idAffectation; }
    public Utilisateur getResponsable() { return responsable; }
    public void setResponsable(Utilisateur responsable) { this.responsable = responsable; }
    public Service getService() { return service; }
    public void setService(Service service) { this.service = service; }
    public OffsetDateTime getDateAffectation() { return dateAffectation; }
    public void setDateAffectation(OffsetDateTime dateAffectation) { this.dateAffectation = dateAffectation; }
    public Boolean getStatut() { return statut; }
    public void setStatut(Boolean statut) { this.statut = statut; }
}
