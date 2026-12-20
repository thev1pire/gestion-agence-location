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
 * Étape 2.2 : Implémentation des règles métier du parc automobile.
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
            throw new RuntimeException("Erreur BDD lors du chargement des véhicules", e);
        }
    }

    @Override
    public List<Vehicule> listerDisponibles() {
        try {
            return vehiculeDao.findByStatut(StatutVehicule.DISPONIBLE);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur BDD lors du filtrage des véhicules disponibles", e);
        }
    }

    @Override
    public Vehicule ajouterVehicule(Vehicule v) {
        normaliserEtValider(v);
        try {
            if (vehiculeDao.existsByImmatriculation(v.getImmatriculation(), null)) {
                throw new BusinessException("ERR-08",
                        "Un véhicule avec l'immatriculation « " + v.getImmatriculation() + " » existe déjà.");
            }
            v.setStatut(StatutVehicule.DISPONIBLE);
            return vehiculeDao.save(v);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur BDD lors de l'ajout du véhicule", e);
        }
    }

    @Override
    public Vehicule modifierVehicule(Vehicule v) {
        if (v == null || v.getId() == null) {
            throw new BusinessException("ERR-01", "Veuillez sélectionner un véhicule existant à modifier.");
        }
        normaliserEtValider(v);
        try {
            if (vehiculeDao.existsByImmatriculation(v.getImmatriculation(), v.getId())) {
                throw new BusinessException("ERR-08",
                        "Un autre véhicule possède déjà l'immatriculation « " + v.getImmatriculation() + " ».");
            }
            vehiculeDao.update(v);
            return v;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur BDD lors de la mise à jour du véhicule", e);
        }
    }

    @Override
    public void supprimerVehicule(Long id) {
        if (id == null) {
            throw new BusinessException("ERR-01", "Veuillez sélectionner un véhicule à supprimer.");
        }
        try {
            Vehicule v = vehiculeDao.findById(id)
                    .orElseThrow(() -> new BusinessException("ERR-01", "Le véhicule sélectionné est introuvable."));

            if (v.getStatut() == StatutVehicule.LOUE) {
                throw new BusinessException("ERR-11",
                        "Impossible de supprimer " + v.getMarque() + " " + v.getModele() + " : ce véhicule est actuellement LOUÉ.");
            }
            if (locationDao.countByVehiculeId(id) > 0) {
                throw new BusinessException("ERR-11",
                        "Impossible de supprimer ce véhicule car des contrats de location historiques y sont rattachés.");
            }
            vehiculeDao.deleteById(id);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur BDD lors de la suppression du véhicule", e);
        }
    }

    private void normaliserEtValider(Vehicule v) {
        if (v == null || estVide(v.getImmatriculation()) || estVide(v.getMarque()) || estVide(v.getModele())) {
            throw new BusinessException("ERR-00", "L'immatriculation, la marque et le modèle sont obligatoires.");
        }
        v.setImmatriculation(v.getImmatriculation().trim().toUpperCase());
        v.setMarque(v.getMarque().trim());
        v.setModele(v.getModele().trim());
        if (v.getAnnee() < 1995 || v.getAnnee() > 2035) {
            throw new BusinessException("ERR-09", "L'année du véhicule doit être comprise entre 1995 et 2035.");
        }
        if (v.getPrixParJour() == null || v.getPrixParJour().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("ERR-09", "Le prix journalier doit être strictement positif (> 0 DH).");
        }
    }

    private boolean estVide(String s) {
        return s == null || s.trim().isEmpty();
    }
}
