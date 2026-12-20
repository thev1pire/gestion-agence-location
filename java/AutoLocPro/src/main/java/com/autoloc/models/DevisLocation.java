package com.autoloc.models;

import java.math.BigDecimal;

/**
 * DTO portant le résultat du calcul tarifaire temps réel (avec ou sans remise > 7 jours).
 */
public class DevisLocation {

    private final long nombreJours;
    private final BigDecimal prixParJour;
    private final BigDecimal tauxRemise;
    private final BigDecimal montantBrut;
    private final BigDecimal montantRemise;
    private final BigDecimal montantTotal;
    private final boolean remiseAppliquee;

    public DevisLocation(long nombreJours, BigDecimal prixParJour, BigDecimal tauxRemise,
                         BigDecimal montantBrut, BigDecimal montantRemise, BigDecimal montantTotal) {
        this.nombreJours = nombreJours;
        this.prixParJour = prixParJour;
        this.tauxRemise = tauxRemise;
        this.montantBrut = montantBrut;
        this.montantRemise = montantRemise;
        this.montantTotal = montantTotal;
        this.remiseAppliquee = tauxRemise != null && tauxRemise.compareTo(BigDecimal.ZERO) > 0;
    }

    public long getNombreJours() { return nombreJours; }
    public BigDecimal getPrixParJour() { return prixParJour; }
    public BigDecimal getTauxRemise() { return tauxRemise; }
    public BigDecimal getMontantBrut() { return montantBrut; }
    public BigDecimal getMontantRemise() { return montantRemise; }
    public BigDecimal getMontantTotal() { return montantTotal; }
    public boolean isRemiseAppliquee() { return remiseAppliquee; }
}
