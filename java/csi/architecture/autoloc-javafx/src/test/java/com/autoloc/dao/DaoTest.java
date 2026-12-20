package com.autoloc.dao;

import com.autoloc.dao.impl.ClientDaoImpl;
import com.autoloc.dao.impl.VehiculeDaoImpl;
import com.autoloc.models.Client;
import com.autoloc.models.Vehicule;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Étape 1.5 (projet.pdf) : Classe de test de la couche DAO sans interface graphique.
 * Exécuter après avoir créé la base `autoloc_db` via `sql/schema.sql` et configuré `db.properties`.
 */
public class DaoTest {

    public static void main(String[] args) {
        VehiculeDao vehiculeDao = new VehiculeDaoImpl();
        ClientDao clientDao = new ClientDaoImpl();

        try {
            System.out.println("=== TEST DAO : VEHICULES ===");
            Vehicule v = new Vehicule("99999-T-26", "Dacia", "Sandero", 2025,
                    "Citadine", "Diesel", new BigDecimal("280.00"));
            vehiculeDao.save(v);
            System.out.println("Véhicule inséré avec ID = " + v.getId());

            List<Vehicule> vehicules = vehiculeDao.findAll();
            System.out.println("Total véhicules en BDD : " + vehicules.size());
            vehiculeDao.deleteById(v.getId());
            System.out.println("Véhicule de test supprimé.");

            System.out.println("=== TEST DAO : CLIENTS ===");
            Client c = new Client("TEST999", "TestNom", "TestPrenom",
                    "0600000000", "test@email.ma", "P-TEST-999");
            clientDao.save(c);
            System.out.println("Client inséré avec ID = " + c.getId());
            clientDao.deleteById(c.getId());
            System.out.println("Client de test supprimé.");

            System.out.println("OK : Couche DAO validée !");
        } catch (SQLException e) {
            System.err.println("Erreur SQL lors du test DAO : " + e.getMessage());
        }
    }
}
