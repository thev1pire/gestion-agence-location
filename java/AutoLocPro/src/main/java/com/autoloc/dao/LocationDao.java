package com.autoloc.dao;

import com.autoloc.models.Location;
import com.autoloc.models.StatutLocation;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Étape 1.4 : Contrat DAO dédié à l'entité Location.
 *
 * Les méthodes recevant une {@link Connection} ne la ferment jamais : la connexion
 * appartient à l'appelant (couche Service), qui pilote commit/rollback de la transaction.
 */
public interface LocationDao extends IDao<Location, Long> {

    /**
     * Insère la location dans une transaction fournie par l'appelant
     * (déjà positionnée en autoCommit=false par le Service).
     */
    Location save(Connection conn, Location location) throws SQLException;

    /**
     * Clôture une location (statut CLOTUREE + date de clôture réelle) dans une
     * transaction fournie par l'appelant.
     */
    void cloturer(Connection conn, Long locationId, LocalDate dateClotureReelle) throws SQLException;

    List<Location> findByStatut(StatutLocation statut) throws SQLException;

    long countByVehiculeId(Long vehiculeId) throws SQLException;

    long countByClientId(Long clientId) throws SQLException;
}
