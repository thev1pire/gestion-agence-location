package com.autoloc.dao;

import com.autoloc.models.Location;
import com.autoloc.models.StatutLocation;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Étape 1.4 : Interface DAO dédiée à l'entité Location.
 */
public interface LocationDao extends IDao<Location, Long> {

    Location save(Connection conn, Location location) throws SQLException;

    void cloturer(Connection conn, Long locationId, LocalDate dateClotureReelle) throws SQLException;

    List<Location> findByStatut(StatutLocation statut) throws SQLException;

    long countByVehiculeId(Long vehiculeId) throws SQLException;

    long countByClientId(Long clientId) throws SQLException;
}
