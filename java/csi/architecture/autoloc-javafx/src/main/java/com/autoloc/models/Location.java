package com.autoloc.models;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Étape 1.2 : Modèle représentant la table `location` (lie un Vehicule et un Client).
 */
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

    public Location() {
        this.statut = StatutLocation.EN_COURS;
    }

    public boolean estEnCours() {
        return this.statut == StatutLocation.EN_COURS;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Vehicule getVehicule() { return vehicule; }
    public void setVehicule(Vehicule vehicule) { this.vehicule = vehicule; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }

    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }

    public LocalDate getDateClotureReelle() { return dateClotureReelle; }
    public void setDateClotureReelle(LocalDate dateClotureReelle) { this.dateClotureReelle = dateClotureReelle; }

    public long getNombreJours() { return nombreJours; }
    public void setNombreJours(long nombreJours) { this.nombreJours = nombreJours; }

    public BigDecimal getPrixParJourApplique() { return prixParJourApplique; }
    public void setPrixParJourApplique(BigDecimal prixParJourApplique) { this.prixParJourApplique = prixParJourApplique; }

    public BigDecimal getTauxRemise() { return tauxRemise; }
    public void setTauxRemise(BigDecimal tauxRemise) { this.tauxRemise = tauxRemise; }

    public BigDecimal getMontantBrut() { return montantBrut; }
    public void setMontantBrut(BigDecimal montantBrut) { this.montantBrut = montantBrut; }

    public BigDecimal getMontantRemise() { return montantRemise; }
    public void setMontantRemise(BigDecimal montantRemise) { this.montantRemise = montantRemise; }

    public BigDecimal getMontantTotal() { return montantTotal; }
    public void setMontantTotal(BigDecimal montantTotal) { this.montantTotal = montantTotal; }

    public StatutLocation getStatut() { return statut; }
    public void setStatut(StatutLocation statut) { this.statut = statut; }
}
