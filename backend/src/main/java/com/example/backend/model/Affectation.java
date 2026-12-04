package com.example.backend.model;

import java.time.OffsetDateTime;

public class Affectation {
    private Integer idAffectation;

    private Utilisateur responsable;

    private Service service;


    private OffsetDateTime dateAffectation;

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
