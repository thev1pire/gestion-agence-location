package com.autoloc.models;

import java.math.BigDecimal;

/**
 * Étape 1.2 : Entité métier représentant la table `vehicule`.
 */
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

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }

    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }

    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }

    public int getAnnee() { return annee; }
    public void setAnnee(int annee) { this.annee = annee; }

    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    public String getCarburant() { return carburant; }
    public void setCarburant(String carburant) { this.carburant = carburant; }

    public BigDecimal getPrixParJour() { return prixParJour; }
    public void setPrixParJour(BigDecimal prixParJour) { this.prixParJour = prixParJour; }

    public StatutVehicule getStatut() { return statut; }
    public void setStatut(StatutVehicule statut) { this.statut = statut; }

    @Override
    public String toString() {
        String tag = statut == StatutVehicule.DISPONIBLE ? "[DISPONIBLE]" : "[LOUÉ]";
        return String.format("%s %s %s (%s) — %s DH/j", tag, marque, modele, immatriculation, prixParJour);
    }
}
