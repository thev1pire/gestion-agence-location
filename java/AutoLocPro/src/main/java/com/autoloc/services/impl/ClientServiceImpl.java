package com.autoloc.services.impl;

import com.autoloc.dao.ClientDao;
import com.autoloc.dao.LocationDao;
import com.autoloc.exceptions.BusinessException;
import com.autoloc.models.Client;
import com.autoloc.services.ClientService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Étape 2.2 : Implémentation des règles métier liées aux clients.
 */
public class ClientServiceImpl implements ClientService {

    private final ClientDao clientDao;
    private final LocationDao locationDao;

    public ClientServiceImpl(ClientDao clientDao, LocationDao locationDao) {
        this.clientDao = clientDao;
        this.locationDao = locationDao;
    }

    @Override
    public List<Client> listerTous() {
        try {
            return clientDao.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur BDD lors du chargement des clients", e);
        }
    }

    @Override
    public List<Client> rechercher(String motCle) {
        if (motCle == null || motCle.trim().isEmpty()) {
            return listerTous();
        }
        try {
            return clientDao.search(motCle.trim());
        } catch (SQLException e) {
            throw new RuntimeException("Erreur BDD lors de la recherche clients", e);
        }
    }

    @Override
    public Client ajouterClient(Client c) {
        normaliserEtValider(c);
        try {
            if (clientDao.existsByCinOrPermis(c.getCin(), c.getNumeroPermis(), null)) {
                throw new BusinessException("ERR-10", "Un client avec ce CIN ou ce numéro de permis existe déjà.");
            }
            if (c.getDateInscription() == null) {
                c.setDateInscription(LocalDate.now());
            }
            return clientDao.save(c);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur BDD lors de l'ajout du client", e);
        }
    }

    @Override
    public Client modifierClient(Client c) {
        if (c == null || c.getId() == null) {
            throw new BusinessException("ERR-02", "Veuillez sélectionner un client existant à modifier.");
        }
        normaliserEtValider(c);
        try {
            if (clientDao.existsByCinOrPermis(c.getCin(), c.getNumeroPermis(), c.getId())) {
                throw new BusinessException("ERR-10", "Un autre client possède déjà ce CIN ou ce numéro de permis.");
            }
            clientDao.update(c);
            return c;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur BDD lors de la modification du client", e);
        }
    }

    @Override
    public void supprimerClient(Long id) {
        if (id == null) {
            throw new BusinessException("ERR-02", "Veuillez sélectionner un client à supprimer.");
        }
        try {
            Client c = clientDao.findById(id)
                    .orElseThrow(() -> new BusinessException("ERR-02", "Le client sélectionné est introuvable."));
            long nbLocations = locationDao.countByClientId(id);
            if (nbLocations > 0) {
                throw new BusinessException("ERR-12",
                        "Impossible de supprimer " + c.getNomComplet() + " : ce client possède " + nbLocations + " location(s) enregistrée(s).");
            }
            clientDao.deleteById(id);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur BDD lors de la suppression du client", e);
        }
    }

    private void normaliserEtValider(Client c) {
        if (c == null || estVide(c.getCin()) || estVide(c.getNom()) || estVide(c.getPrenom())
                || estVide(c.getTelephone()) || estVide(c.getNumeroPermis())) {
            throw new BusinessException("ERR-00", "Les champs CIN, Nom, Prénom, Téléphone et N° Permis sont obligatoires.");
        }
        c.setCin(c.getCin().trim().toUpperCase());
        c.setNom(c.getNom().trim());
        c.setPrenom(c.getPrenom().trim());
        c.setTelephone(c.getTelephone().trim());
        c.setNumeroPermis(c.getNumeroPermis().trim().toUpperCase());
        if (c.getEmail() != null) {
            c.setEmail(c.getEmail().trim());
        }
    }

    private boolean estVide(String s) {
        return s == null || s.trim().isEmpty();
    }
}
