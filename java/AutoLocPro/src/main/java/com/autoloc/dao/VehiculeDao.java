package com.autoloc.dao;

import com.autoloc.models.StatutVehicule;
import com.autoloc.models.Vehicule;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface VehiculeDao extends IDao<Vehicule, Long> {

    List<Vehicule> findByStatut(StatutVehicule statut) throws SQLException;

    boolean existsByImmatriculation(String immatriculation, Long excludeId) throws SQLException;

    void updateStatut(Connection conn, Long vehiculeId, StatutVehicule statut) throws SQLException;
}
