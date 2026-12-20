package com.autoloc.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Étape 1.4 : Interface CRUD générique pour la couche DAO.
 * Aucune règle métier dans le DAO : uniquement persistance et lecture SQL.
 */
public interface IDao<T, ID> {

    T save(T entity) throws SQLException;

    void update(T entity) throws SQLException;

    void deleteById(ID id) throws SQLException;

    Optional<T> findById(ID id) throws SQLException;

    List<T> findAll() throws SQLException;
}
