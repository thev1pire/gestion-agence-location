package com.autoloc.dao;

import com.autoloc.models.StatutVehicule;
import com.autoloc.models.Vehicule;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Étape 1.4 : Contrat DAO dédié à l'entité Vehicule.
 */
public interface VehiculeDao extends IDao<Vehicule, Long> {

    List<Vehicule> findByStatut(StatutVehicule statut) throws SQLException;

    /**
     * Vérifie si une immatriculation existe déjà.
     * Variante alignée sur le diagramme de classes/UML (utilisée à l'insertion).
     */
    default boolean existsByImmatriculation(String immatriculation) throws SQLException {
        return existsByImmatriculation(immatriculation, null);
    }

    /**
     * Vérifie si une immatriculation existe déjà en ignorant éventuellement un véhicule
     * (excludeId = id du véhicule en cours de modification, ou null à l'insertion).
     */
    boolean existsByImmatriculation(String immatriculation, Long excludeId) throws SQLException;

    /**
     * Change le statut d'un véhicule en utilisant la connexion fournie par l'appelant
     * afin de participer à la transaction SQL ouverte par la couche Service.
     */
    void updateStatut(Connection conn, Long vehiculeId, StatutVehicule statut) throws SQLException;
}
