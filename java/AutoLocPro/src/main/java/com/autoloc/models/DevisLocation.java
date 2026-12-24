package com.autoloc.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO portant le résultat du calcul tarifaire temps réel (avec ou sans remise > 7 jours).
 */
@Data

@NoArgsConstructor(force = true)
@AllArgsConstructor
public class DevisLocation {

    private final long nombreJours;
    private final BigDecimal prixParJour;
    private final BigDecimal tauxRemise;
    private final BigDecimal montantBrut;
    private final BigDecimal montantRemise;
    private final BigDecimal montantTotal;
    private final boolean remiseAppliquee;


}
