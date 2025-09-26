package com.example.project;

import java.sql.Date;

public class AchatAffichage{
    private int numachat;
    private String voiture;
    private String client;
    private Date date;
    private int qte;
    private int prix;

    public AchatAffichage(int numachat, String voiture, String client, Date date, int qte, int prix) {
        this.numachat = numachat;
        this.voiture = voiture;
        this.client = client;
        this.date = date;
        this.qte = qte;
        this.prix = prix;
    }

    // Getters
    public int getNumachat() { return numachat; }
    public String getVoiture() { return voiture; }
    public String getClient() { return client; }
    public Date getDate() { return date; }
    public int getQte() { return qte; }
    public int getPrix() { return prix; }

    // Setters
    public void setNumachat(int numachat) { this.numachat = numachat; }
    public void setVoiture(String voiture) { this.voiture = voiture; }
    public void setClient(String client) { this.client = client; }
    public void setDate(Date date) { this.date = date; }
    public void setQte(int qte) { this.qte = qte; }
    public void setPrix(int prix) { this.prix = prix; }
}