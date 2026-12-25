package com.autoloc.models;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

/**
 *  Entité métier représentant la table `vehicule`.
 */
@Data
@AllArgsConstructor
public class Vehicule {

    private Long id;
    private String immatriculation;
    private String marque;
    private String modele;
    private int annee;
    private String categorie;
    private String carburant;
    private BigDecimal prixParJour;
    private StatutVehicule statut;

    public Vehicule() {
        this.statut = StatutVehicule.DISPONIBLE;
    }

    public Vehicule(String immatriculation, String marque, String modele, int annee,
                    String categorie, String carburant, BigDecimal prixParJour) {
        this.immatriculation = immatriculation;
        this.marque = marque;
        this.modele = modele;
        this.annee = annee;
        this.categorie = categorie;
        this.carburant = carburant;
        this.prixParJour = prixParJour;
        this.statut = StatutVehicule.DISPONIBLE;
    }

    public boolean estDisponible() {
        return this.statut == StatutVehicule.DISPONIBLE;
    }

    @Override
    public String toString() {
        String tag = statut == StatutVehicule.DISPONIBLE ? "[DISPONIBLE]" : "[LOUÉ]";
        return String.format("%s %s %s (%s) — %s DH/j", tag, marque, modele, immatriculation, prixParJour);
    }
}
