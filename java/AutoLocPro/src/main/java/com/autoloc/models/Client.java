package com.autoloc.models;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

/**
 *  Entité métier représentant la table `client`.
 */
@Data
@AllArgsConstructor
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

    @Override
    public String toString() {
        return getNomComplet() + " — CIN : " + cin;
    }
}
