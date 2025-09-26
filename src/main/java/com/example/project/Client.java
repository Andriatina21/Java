package com.example.project;

public class Client {
    private int idcli;
    private String nom;
    private String mail;

    public  Client(int idcli, String nom, String mail) {
        this.idcli = idcli;
        this.nom = nom;
        this.mail = mail;
    }

    //Getters
    public int getIdcli() {return idcli;}
    public String getNom() {return nom;}
    public String getMail() {return mail;}

    //Setters
    public void setIdcli(int idcli) { this.idcli = idcli;}
    public void setNom(String nom) {this.nom = nom;}
    public void setMail(String mail) {this.mail = mail;}
}
