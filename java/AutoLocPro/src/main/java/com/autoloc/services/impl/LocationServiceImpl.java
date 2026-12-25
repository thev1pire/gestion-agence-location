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
 * - Contrôle cohérence des dates : dateFin > dateDebut (ERR-04)
 * - Blocage strict si véhicule déjà LOUE (ERR-06)
 * - Calcul automatique (jours × prix/jour) + remise 10% si durée > 7 jours
 * - Transactions atomiques DISPONIBLE <-> LOUE à la création et à la clôture
 */
public class LocationServiceImpl implements LocationService {

    public static final int SEUIL_REMISE_JOURS = 7;
    public static final BigDecimal TAUX_REMISE_LONGUE_DUREE = new BigDecimal("0.10");

    private final LocationDao locationDao;
    private final VehiculeDao vehiculeDao;
    private final ClientDao clientDao;
    private final boolean useJdbcTransaction;

    public LocationServiceImpl(LocationDao locationDao, VehiculeDao vehiculeDao, ClientDao clientDao) {
        this(locationDao, vehiculeDao, clientDao, true);
    }

    public LocationServiceImpl(LocationDao locationDao, VehiculeDao vehiculeDao, ClientDao clientDao,
                               boolean useJdbcTransaction) {
        this.locationDao = locationDao;
        this.vehiculeDao = vehiculeDao;
        this.clientDao = clientDao;
        this.useJdbcTransaction = useJdbcTransaction;
    }

    @Override
    public DevisLocation calculerDevis(Vehicule vehicule, LocalDate dateDebut, LocalDate dateFin) {
        if (vehicule == null || vehicule.getPrixParJour() == null) {
            throw new BusinessException("ERR-01", "Veuillez sélectionner un véhicule valide.");
        }
        if (dateDebut == null || dateFin == null) {
            throw new BusinessException("ERR-03", "Les dates de début et de fin sont obligatoires.");
        }
        if (!dateFin.isAfter(dateDebut)) {
            throw new BusinessException("ERR-04",
                    "La date de fin doit être strictement postérieure à la date de début (dateFin > dateDebut).");
        }

        long jours = ChronoUnit.DAYS.between(dateDebut, dateFin);
        BigDecimal prixJour = vehicule.getPrixParJour().setScale(2, RoundingMode.HALF_UP);
        BigDecimal brut = prixJour.multiply(BigDecimal.valueOf(jours)).setScale(2, RoundingMode.HALF_UP);

        BigDecimal tauxRemise = jours > SEUIL_REMISE_JOURS ? TAUX_REMISE_LONGUE_DUREE : BigDecimal.ZERO.setScale(2);
        BigDecimal remise = brut.multiply(tauxRemise).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = brut.subtract(remise).setScale(2, RoundingMode.HALF_UP);
        boolean remiseApp = tauxRemise.compareTo(BigDecimal.ZERO) > 0;
        return new DevisLocation(jours, prixJour, tauxRemise, brut, remise, total, remiseApp);

    }

    @Override
    public Location creerLocation(Long clientId, Long vehiculeId, LocalDate dateDebut, LocalDate dateFin) {
        if (clientId == null) {
            throw new BusinessException("ERR-02", "Veuillez sélectionner un client.");
        }
        if (vehiculeId == null) {
            throw new BusinessException("ERR-01", "Veuillez sélectionner un véhicule.");
        }
        try {
            Client client = clientDao.findById(clientId)
                    .orElseThrow(() -> new BusinessException("ERR-02", "Le client sélectionné est introuvable."));
            Vehicule vehicule = vehiculeDao.findById(vehiculeId)
                    .orElseThrow(() -> new BusinessException("ERR-01", "Le véhicule sélectionné est introuvable."));

            DevisLocation devis = calculerDevis(vehicule, dateDebut, dateFin);

            if (vehicule.getStatut() == StatutVehicule.LOUE) {
                throw new BusinessException("ERR-06",
                        "Opération refusée : " + vehicule.getMarque() + " " + vehicule.getModele()
                                + " (" + vehicule.getImmatriculation() + ") est déjà en cours de location.");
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

            if (useJdbcTransaction) {
                try (Connection conn = DBConnection.getConnection()) {
                    conn.setAutoCommit(false);
                    try {
                        locationDao.save(conn, location);
                        vehiculeDao.updateStatut(conn, vehicule.getId(), StatutVehicule.LOUE);
                        conn.commit();
                    } catch (SQLException ex) {
                        conn.rollback();
                        throw ex;
                    }
                }
            } else {
                locationDao.save(null, location);
                vehiculeDao.updateStatut(null, vehicule.getId(), StatutVehicule.LOUE);
            }
            vehicule.setStatut(StatutVehicule.LOUE);
            return location;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur BDD lors de l'enregistrement de la location", e);
        }
    }

    @Override
    public Location cloturerLocation(Long locationId) {
        if (locationId == null) {
            throw new BusinessException("ERR-01", "Veuillez sélectionner une location à clôturer.");
        }
        try {
            Location location = locationDao.findById(locationId)
                    .orElseThrow(() -> new BusinessException("ERR-01", "La location sélectionnée est introuvable."));

            if (location.getStatut() == StatutLocation.CLOTUREE) {
                throw new BusinessException("ERR-07", "Cette location est déjà clôturée.");
            }

            LocalDate dateCloture = LocalDate.now();
            if (useJdbcTransaction) {
                try (Connection conn = DBConnection.getConnection()) {
                    conn.setAutoCommit(false);
                    try {
                        locationDao.cloturer(conn, locationId, dateCloture);
                        vehiculeDao.updateStatut(conn, location.getVehicule().getId(), StatutVehicule.DISPONIBLE);
                        conn.commit();
                    } catch (SQLException ex) {
                        conn.rollback();
                        throw ex;
                    }
                }
            } else {
                locationDao.cloturer(null, locationId, dateCloture);
                vehiculeDao.updateStatut(null, location.getVehicule().getId(), StatutVehicule.DISPONIBLE);
            }

            location.setStatut(StatutLocation.CLOTUREE);
            location.setDateClotureReelle(dateCloture);
            location.getVehicule().setStatut(StatutVehicule.DISPONIBLE);
            return location;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur BDD lors de la clôture de la location", e);
        }
    }

    @Override
    public List<Location> listerToutes() {
        try {
            return locationDao.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur BDD lors du chargement des locations", e);
        }
    }

    @Override
    public List<Location> listerEnCours() {
        try {
            return locationDao.findByStatut(StatutLocation.EN_COURS);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur BDD lors du chargement des locations en cours", e);
        }
    }

    @Override
    public List<Location> listerCloturees() {
        try {
            return locationDao.findByStatut(StatutLocation.CLOTUREE);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur BDD lors du chargement des locations clôturées", e);
        }
    }

    @Override
    public BigDecimal calculerChiffreAffairesTotal() {
        return listerToutes().stream()
                .map(Location::getMontantTotal)
                .filter(m -> m != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
