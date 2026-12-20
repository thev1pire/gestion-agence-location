package com.autoloc.dao;

import com.autoloc.dao.impl.ClientDaoImpl;
import com.autoloc.dao.impl.VehiculeDaoImpl;
import com.autoloc.models.Client;
import com.autoloc.models.Vehicule;
import com.autoloc.utils.DatabaseInitializer;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Étape 1.5 (projet.pdf) : Validation de la couche DAO en console sans interface graphique.
 * Dans IntelliJ IDEA : choisir la configuration "2. Tester Couche DAO (Étape 1.5)" puis cliquer Run ▶.
 */
public class DaoTest {

    public static void main(String[] args) {
        DatabaseInitializer.initIfNeeded();

        VehiculeDao vehiculeDao = new VehiculeDaoImpl();
        ClientDao clientDao = new ClientDaoImpl();

        try {
            System.out.println("=== [ÉTAPE 1.5] TEST COUCHE DAO ===");

            Vehicule v = new Vehicule("TEST-999-A", "Renault", "Mégane", 2025,
                    "Berline", "Diesel", new BigDecimal("420.00"));
            vehiculeDao.save(v);
            System.out.println("1. Véhicule inséré avec ID = " + v.getId());

            List<Vehicule> tous = vehiculeDao.findAll();
            System.out.println("2. Nombre total de véhicules en base : " + tous.size());

            vehiculeDao.deleteById(v.getId());
            System.out.println("3. Véhicule de test supprimé avec succès.");

            Client c = new Client("TESTCIN99", "Berrada", "Omar",
                    "06 60 00 11 22", "o.berrada@email.ma", "P-TEST-9999");
            clientDao.save(c);
            System.out.println("4. Client inséré avec ID = " + c.getId());

            clientDao.deleteById(c.getId());
            System.out.println("5. Client de test supprimé avec succès.");

            System.out.println("=== SUCCÈS : Couche DAO opérationnelle ! ===");
        } catch (SQLException e) {
            System.err.println("Erreur SQL pendant le test DAO : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
