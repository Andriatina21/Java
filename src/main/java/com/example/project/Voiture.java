package com.example.project;

public class Voiture {
    private int idvoit;
    private String design;
    private int prix;
    private int nombre;

    public Voiture(int idvoit, String design, int prix, int nombre) {
        this.idvoit = idvoit;
        this.design = design;
        this.prix = prix;
        this.nombre = nombre;
    }

    // Getters
    public int getIdvoit() { return idvoit; }
    public String getDesign() { return design; }
    public int getPrix() { return prix; }
    public int getNombre() { return nombre; }

    // Setters
    public void setIdvoit(int idvoit) { this.idvoit = idvoit; }
    public void setDesign(String design) { this.design = design; }
    public void setPrix(int prix) { this.prix = prix; }
    public void setNombre(int nombre) { this.nombre = nombre; }
}