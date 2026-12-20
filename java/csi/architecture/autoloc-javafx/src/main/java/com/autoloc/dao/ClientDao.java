package com.autoloc.dao;

import com.autoloc.models.Client;

import java.sql.SQLException;
import java.util.List;

/**
 * Étape 1.4 : Interface DAO dédiée à l'entité Client.
 */
public interface ClientDao extends IDao<Client, Long> {

    List<Client> search(String motCle) throws SQLException;

    boolean existsByCinOrPermis(String cin, String numeroPermis, Long excludeId) throws SQLException;
}
