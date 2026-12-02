package com.example.backend.model;

import jakarta.persistence.*;

import java.time.LocalTime;

@Entity
@Table(name = "service", uniqueConstraints = {
    @UniqueConstraint(name = "uq_service", columnNames = {"id_etablissement", "nom"}),
    @UniqueConstraint(name = "uq_prefixe_service", columnNames = {"id_etablissement", "prefixe_ticket"})
})
public class Service {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_service")
    private Integer idService;

    @Column(name = "nom", nullable = false, length = 150)
    private String nom;
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_etablissement", nullable = false)
    private Etablissement etablissement;

    @Column(name = "duree_moyenne", nullable = false)
    private Integer dureeMoyenne;
    @Column(name = "heure_ouverture", nullable = false)
    private LocalTime heureOuverture;
    @Column(name = "heure_fermeture", nullable = false)
    private LocalTime heureFermeture;
    @Column(name = "prefixe_ticket", nullable = false, length = 10)
    private String prefixeTicket;
    @Column(name = "statut", nullable = false)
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
