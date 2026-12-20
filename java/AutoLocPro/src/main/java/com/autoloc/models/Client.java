package com.autoloc.models;

import java.time.LocalDate;

/**
 * Étape 1.2 : Entité métier représentant la table `client`.
 */
public class Client {

    private Long id;
    private String cin;
    private String nom;
    private String prenom;
    private String telephone;
    private String email;
    private String numeroPermis;
    private LocalDate dateInscription;

    public Client() {
        this.dateInscription = LocalDate.now();
    }

    public Client(String cin, String nom, String prenom, String telephone,
                  String email, String numeroPermis) {
        this.cin = cin;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.email = email;
        this.numeroPermis = numeroPermis;
        this.dateInscription = LocalDate.now();
    }

    public String getNomComplet() {
        return (nom != null ? nom : "") + " " + (prenom != null ? prenom : "");
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCin() { return cin; }
    public void setCin(String cin) { this.cin = cin; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNumeroPermis() { return numeroPermis; }
    public void setNumeroPermis(String numeroPermis) { this.numeroPermis = numeroPermis; }

    public LocalDate getDateInscription() { return dateInscription; }
    public void setDateInscription(LocalDate dateInscription) { this.dateInscription = dateInscription; }

    @Override
    public String toString() {
        return getNomComplet() + " — CIN : " + cin;
    }
}
