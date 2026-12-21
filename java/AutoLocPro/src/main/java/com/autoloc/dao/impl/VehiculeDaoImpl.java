package com.autoloc.dao.impl;

import com.autoloc.dao.VehiculeDao;
import com.autoloc.models.StatutVehicule;
import com.autoloc.models.Vehicule;
import com.autoloc.utils.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Étape 1.4 : Implémentation JDBC de VehiculeDao (PreparedStatement + try-with-resources).
 *
 * Chaque méthode ouvre sa propre connexion, sauf {@link #updateStatut(Connection, Long, StatutVehicule)}
 * qui utilise la connexion transactionnelle fournie par le Service sans la fermer.
 */
public class VehiculeDaoImpl implements VehiculeDao {

    @Override
    public Vehicule save(Vehicule v) throws SQLException {
        String sql = """
                INSERT INTO vehicule (immatriculation, marque, modele, annee, categorie, carburant, prix_par_jour, statut)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, v.getImmatriculation());
            ps.setString(2, v.getMarque());
            ps.setString(3, v.getModele());
            ps.setInt(4, v.getAnnee());
            ps.setString(5, v.getCategorie());
            ps.setString(6, v.getCarburant());
            ps.setBigDecimal(7, v.getPrixParJour());
            ps.setString(8, v.getStatut().name());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    v.setId(keys.getLong(1));
                }
            }
        }
        return v;
    }

    @Override
    public void update(Vehicule v) throws SQLException {
        String sql = """
                UPDATE vehicule
                SET immatriculation = ?, marque = ?, modele = ?, annee = ?,
                    categorie = ?, carburant = ?, prix_par_jour = ?, statut = ?
                WHERE id = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getImmatriculation());
            ps.setString(2, v.getMarque());
            ps.setString(3, v.getModele());
            ps.setInt(4, v.getAnnee());
            ps.setString(5, v.getCategorie());
            ps.setString(6, v.getCarburant());
            ps.setBigDecimal(7, v.getPrixParJour());
            ps.setString(8, v.getStatut().name());
            ps.setLong(9, v.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void deleteById(Long id) throws SQLException {
        String sql = "DELETE FROM vehicule WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<Vehicule> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM vehicule WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Vehicule> findAll() throws SQLException {
        String sql = "SELECT * FROM vehicule ORDER BY id DESC";
        List<Vehicule> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public List<Vehicule> findByStatut(StatutVehicule statut) throws SQLException {
        String sql = "SELECT * FROM vehicule WHERE statut = ? ORDER BY id DESC";
        List<Vehicule> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public boolean existsByImmatriculation(String immatriculation, Long excludeId) throws SQLException {
        String sql = excludeId == null
                ? "SELECT COUNT(*) FROM vehicule WHERE UPPER(immatriculation) = UPPER(?)"
                : "SELECT COUNT(*) FROM vehicule WHERE UPPER(immatriculation) = UPPER(?) AND id <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, immatriculation);
            if (excludeId != null) {
                ps.setLong(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        }
    }

    @Override
    public void updateStatut(Connection conn, Long vehiculeId, StatutVehicule statut) throws SQLException {
        String sql = "UPDATE vehicule SET statut = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut.name());
            ps.setLong(2, vehiculeId);
            ps.executeUpdate();
        }
    }

    private Vehicule mapRow(ResultSet rs) throws SQLException {
        Vehicule v = new Vehicule();
        v.setId(rs.getLong("id"));
        v.setImmatriculation(rs.getString("immatriculation"));
        v.setMarque(rs.getString("marque"));
        v.setModele(rs.getString("modele"));
        v.setAnnee(rs.getInt("annee"));
        v.setCategorie(rs.getString("categorie"));
        v.setCarburant(rs.getString("carburant"));
        v.setPrixParJour(new BigDecimal(rs.getString("prix_par_jour")));
        v.setStatut(StatutVehicule.valueOf(rs.getString("statut")));
        return v;
    }
}
