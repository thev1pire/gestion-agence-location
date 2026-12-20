package com.autoloc.services.impl;

import com.autoloc.dao.LocationDao;
import com.autoloc.dao.VehiculeDao;
import com.autoloc.exceptions.BusinessException;
import com.autoloc.models.StatutVehicule;
import com.autoloc.models.Vehicule;
import com.autoloc.services.VehiculeService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Étape 2.2 : Implémentation de VehiculeService (reçoit ses DAO par interface).
 */
public class VehiculeServiceImpl implements VehiculeService {

    private final VehiculeDao vehiculeDao;
    private final LocationDao locationDao;

    public VehiculeServiceImpl(VehiculeDao vehiculeDao, LocationDao locationDao) {
        this.vehiculeDao = vehiculeDao;
        this.locationDao = locationDao;
    }

    @Override
    public List<Vehicule> listerTous() {
        try {
            return vehiculeDao.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur technique lors du chargement des véhicules", e);
        }
    }

    @Override
    public List<Vehicule> listerDisponibles() {
        try {
            return vehiculeDao.findByStatut(StatutVehicule.DISPONIBLE);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur technique lors du filtrage des véhicules disponibles", e);
        }
    }

    @Override
    public Vehicule ajouterVehicule(Vehicule v) {
        validerChamps(v);
        try {
            if (vehiculeDao.existsByImmatriculation(v.getImmatriculation(), null)) {
                throw new BusinessException("ERR-08", "Un véhicule avec cette immatriculation existe déjà.");
            }
            v.setStatut(StatutVehicule.DISPONIBLE);
            return vehiculeDao.save(v);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur technique lors de l'ajout du véhicule", e);
        }
    }

    @Override
    public Vehicule modifierVehicule(Vehicule v) {
        if (v == null || v.getId() == null) {
            throw new BusinessException("ERR-01", "Le véhicule à modifier est introuvable.");
        }
        validerChamps(v);
        try {
            if (vehiculeDao.existsByImmatriculation(v.getImmatriculation(), v.getId())) {
                throw new BusinessException("ERR-08", "Un autre véhicule possède déjà cette immatriculation.");
            }
            vehiculeDao.update(v);
            return v;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur technique lors de la modification du véhicule", e);
        }
    }

    @Override
    public void supprimerVehicule(Long id) {
        try {
            Vehicule v = vehiculeDao.findById(id)
                    .orElseThrow(() -> new BusinessException("ERR-01", "Le véhicule sélectionné est introuvable."));
            if (v.getStatut() == StatutVehicule.LOUE) {
                throw new BusinessException("ERR-11", "Impossible de supprimer un véhicule actuellement loué.");
            }
            if (locationDao.countByVehiculeId(id) > 0) {
                throw new BusinessException("ERR-11", "Impossible de supprimer un véhicule lié à un historique de locations.");
            }
            vehiculeDao.deleteById(id);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur technique lors de la suppression du véhicule", e);
        }
    }

    private void validerChamps(Vehicule v) {
        if (v == null || estVide(v.getImmatriculation()) || estVide(v.getMarque()) || estVide(v.getModele())) {
            throw new BusinessException("ERR-00", "L'immatriculation, la marque et le modèle sont obligatoires.");
        }
        if (v.getPrixParJour() == null || v.getPrixParJour().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("ERR-09", "Le prix journalier doit être strictement positif.");
        }
    }

    private boolean estVide(String s) {
        return s == null || s.trim().isEmpty();
    }
}
