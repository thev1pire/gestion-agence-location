package com.autoloc.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 *  Entité métier représentant la table `vehicule`.
 */
@Data

@NoArgsConstructor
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


}
