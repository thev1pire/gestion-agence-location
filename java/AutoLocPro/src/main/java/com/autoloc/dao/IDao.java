package com.autoloc.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Étape 1.4 : Interface CRUD générique pour la couche d'accès aux données (DAO).
 *
 * Contrat commun aux 3 DAO (Vehicule, Client, Location). Les implémentations JDBC
 * ne contiennent aucune règle métier : elles lisent et écrivent uniquement les données.
 *
 * @param <T>  type de l'entité manipulée
 * @param <ID> type de la clé primaire
 */
public interface IDao<T, ID> {

    /**
     * Insère l'entité et renseigne son identifiant généré (clé auto-incrémentée).
     */
    T save(T entity) throws SQLException;

    /**
     * Met à jour l'ensemble des colonnes modifiables de l'entité (identifiée par son id).
     */
    void update(T entity) throws SQLException;

    /**
     * Supprime la ligne correspondant à l'identifiant fourni.
     */
    void deleteById(ID id) throws SQLException;

    /**
     * Recherche une entité par sa clé primaire.
     */
    Optional<T> findById(ID id) throws SQLException;

    /**
     * Retourne toutes les entités de la table.
     */
    List<T> findAll() throws SQLException;
}
