package com.autoloc.services.impl;

import com.autoloc.dao.ClientDao;
import com.autoloc.dao.LocationDao;
import com.autoloc.dao.VehiculeDao;
import com.autoloc.exceptions.BusinessException;
import com.autoloc.models.*;
import com.autoloc.services.LocationService;
import com.autoloc.utils.DBConnection;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Étape 2.2 : Cœur métier de l'application (LocationServiceImpl).
 * - Vérification stricte : dateFin > dateDebut
 * - Blocage si véhicule déjà au statut LOUE
 * - Calcul automatique (jours × prix/jour) avec remise 10% si durée > 7 jours
 * - Transitions automatiques DISPONIBLE <-> LOUE dans une transaction SQL atomique
 */
public class LocationServiceImpl implements LocationService {

    public static final int SEUIL_REMISE_JOURS = 7;
    public static final BigDecimal TAUX_REMISE_LONGUE_DUREE = new BigDecimal("0.10");

    private final LocationDao locationDao;
    private final VehiculeDao vehiculeDao;
    private final ClientDao clientDao;

    public LocationServiceImpl(LocationDao locationDao, VehiculeDao vehiculeDao, ClientDao clientDao) {
        this.locationDao = locationDao;
        this.vehiculeDao = vehiculeDao;
        this.clientDao = clientDao;
    }

    @Override
    public DevisLocation calculerDevis(Vehicule vehicule, LocalDate dateDebut, LocalDate dateFin) {
        if (vehicule == null || vehicule.getPrixParJour() == null) {
            throw new BusinessException("ERR-01", "Le véhicule sélectionné est invalide.");
        }
        if (dateDebut == null || dateFin == null) {
            throw new BusinessException("ERR-03", "Les dates de début et de fin sont obligatoires.");
        }
        if (!dateFin.isAfter(dateDebut)) {
            throw new BusinessException("ERR-04", "La date de fin doit être strictement postérieure à la date de début.");
        }

        long jours = ChronoUnit.DAYS.between(dateDebut, dateFin);
        BigDecimal prixJour = vehicule.getPrixParJour();
        BigDecimal brut = prixJour.multiply(BigDecimal.valueOf(jours)).setScale(2, RoundingMode.HALF_UP);

        BigDecimal tauxRemise = jours > SEUIL_REMISE_JOURS ? TAUX_REMISE_LONGUE_DUREE : BigDecimal.ZERO;
        BigDecimal remise = brut.multiply(tauxRemise).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = brut.subtract(remise).setScale(2, RoundingMode.HALF_UP);

        return new DevisLocation(jours, prixJour, tauxRemise, brut, remise, total);
    }

    @Override
    public Location creerLocation(Long clientId, Long vehiculeId, LocalDate dateDebut, LocalDate dateFin) {
        try {
            Client client = clientDao.findById(clientId)
                    .orElseThrow(() -> new BusinessException("ERR-02", "Le client sélectionné est introuvable."));
            Vehicule vehicule = vehiculeDao.findById(vehiculeId)
                    .orElseThrow(() -> new BusinessException("ERR-01", "Le véhicule sélectionné est introuvable."));

            DevisLocation devis = calculerDevis(vehicule, dateDebut, dateFin);

            if (vehicule.getStatut() == StatutVehicule.LOUE) {
                throw new BusinessException("ERR-06", "Opération refusée : ce véhicule est déjà en cours de location.");
            }

            Location location = new Location();
            location.setClient(client);
            location.setVehicule(vehicule);
            location.setDateDebut(dateDebut);
            location.setDateFin(dateFin);
            location.setNombreJours(devis.getNombreJours());
            location.setPrixParJourApplique(devis.getPrixParJour());
            location.setTauxRemise(devis.getTauxRemise());
            location.setMontantBrut(devis.getMontantBrut());
            location.setMontantRemise(devis.getMontantRemise());
            location.setMontantTotal(devis.getMontantTotal());
            location.setStatut(StatutLocation.EN_COURS);

            // Transaction JDBC atomique : INSERT location + UPDATE vehicule -> LOUE
            try (Connection conn = DBConnection.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    locationDao.save(conn, location);
                    vehiculeDao.updateStatut(conn, vehicule.getId(), StatutVehicule.LOUE);
                    conn.commit();
                    vehicule.setStatut(StatutVehicule.LOUE);
                } catch (SQLException ex) {
                    conn.rollback();
                    throw ex;
                }
            }
            return location;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur technique lors de la création de la location", e);
        }
    }

    @Override
    public Location cloturerLocation(Long locationId) {
        try {
            Location location = locationDao.findById(locationId)
                    .orElseThrow(() -> new BusinessException("ERR-01", "La location sélectionnée est introuvable."));

            if (location.getStatut() == StatutLocation.CLOTUREE) {
                throw new BusinessException("ERR-07", "Cette location est déjà clôturée.");
            }

            LocalDate dateCloture = LocalDate.now();

            // Transaction JDBC atomique : UPDATE location -> CLOTUREE + UPDATE vehicule -> DISPONIBLE
            try (Connection conn = DBConnection.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    locationDao.cloturer(conn, locationId, dateCloture);
                    vehiculeDao.updateStatut(conn, location.getVehicule().getId(), StatutVehicule.DISPONIBLE);
                    conn.commit();
                    location.setStatut(StatutLocation.CLOTUREE);
                    location.setDateClotureReelle(dateCloture);
                    location.getVehicule().setStatut(StatutVehicule.DISPONIBLE);
                } catch (SQLException ex) {
                    conn.rollback();
                    throw ex;
                }
            }
            return location;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur technique lors de la clôture de la location", e);
        }
    }

    @Override
    public List<Location> listerToutes() {
        try {
            return locationDao.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur technique lors du chargement des locations", e);
        }
    }

    @Override
    public List<Location> listerEnCours() {
        try {
            return locationDao.findByStatut(StatutLocation.EN_COURS);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur technique lors du chargement des locations en cours", e);
        }
    }
}
