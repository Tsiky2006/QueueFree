package com.example.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "lieu", uniqueConstraints = @UniqueConstraint(
    name = "uq_lieu", columnNames = {"ville", "quartier"}))
public class Lieu {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_lieu")
    private Integer idLieu;

    @Column(name = "ville", nullable = false, length = 100)
    private String ville;

    @Column(name = "quartier", nullable = false, length = 100)
    private String quartier;

    public Lieu() {}
    public Integer getIdLieu() { return idLieu; }
    public void setIdLieu(Integer idLieu) { this.idLieu = idLieu; }
    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }
    public String getQuartier() { return quartier; }
    public void setQuartier(String quartier) { this.quartier = quartier; }
}
