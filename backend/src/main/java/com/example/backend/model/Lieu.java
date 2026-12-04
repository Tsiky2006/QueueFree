package com.example.backend.model;

public class Lieu {

    private Integer idLieu;

    private String ville;

    private String quartier;

    public Lieu() {}
    public Integer getIdLieu() { return idLieu; }
    public void setIdLieu(Integer idLieu) { this.idLieu = idLieu; }
    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }
    public String getQuartier() { return quartier; }
    public void setQuartier(String quartier) { this.quartier = quartier; }
}
