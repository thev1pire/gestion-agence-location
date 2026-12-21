package com.autoloc.dao;

import com.autoloc.models.Client;

import java.sql.SQLException;
import java.util.List;

/**
 * Étape 1.4 : Contrat DAO dédié à l'entité Client.
 */
public interface ClientDao extends IDao<Client, Long> {

    /**
     * Recherche par nom, prénom, CIN ou téléphone (sous-chaîne, insensible à la casse).
     */
    List<Client> search(String motCle) throws SQLException;

    /**
     * Vérifie si un CIN ou un numéro de permis existe déjà.
     * Variante alignée sur le diagramme de classes/UML (utilisée à l'insertion).
     */
    default boolean existsByCinOrPermis(String cin, String numeroPermis) throws SQLException {
        return existsByCinOrPermis(cin, numeroPermis, null);
    }

    /**
     * Vérifie si un CIN ou un numéro de permis existe déjà en ignorant éventuellement un client
     * (excludeId = id du client en cours de modification, ou null à l'insertion).
     */
    boolean existsByCinOrPermis(String cin, String numeroPermis, Long excludeId) throws SQLException;
}
