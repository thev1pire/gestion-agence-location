package com.autoloc.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 *  Entité métier représentant la table `location`.
 */
@Data

@NoArgsConstructor
@AllArgsConstructor
public class Location {

    private Long id;
    private Vehicule vehicule;
    private Client client;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private LocalDate dateClotureReelle;
    private long nombreJours;
    private BigDecimal prixParJourApplique;
    private BigDecimal tauxRemise;
    private BigDecimal montantBrut;
    private BigDecimal montantRemise;
    private BigDecimal montantTotal;
    private StatutLocation statut;


}
