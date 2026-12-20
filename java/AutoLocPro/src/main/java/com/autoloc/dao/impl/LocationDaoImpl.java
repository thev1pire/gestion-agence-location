package com.autoloc.dao.impl;

import com.autoloc.dao.LocationDao;
import com.autoloc.models.*;
import com.autoloc.utils.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Étape 1.4 : Implémentation JDBC de LocationDao (supporte les transactions partagées).
 */
public class LocationDaoImpl implements LocationDao {

    private static final String SELECT_JOIN = """
            SELECT l.*,
                   v.immatriculation, v.marque, v.modele, v.annee, v.categorie, v.carburant, v.prix_par_jour, v.statut AS v_statut,
                   c.cin, c.nom, c.prenom, c.telephone, c.email, c.numero_permis, c.date_inscription
            FROM location l
            JOIN vehicule v ON l.vehicule_id = v.id
            JOIN client c ON l.client_id = c.id
            """;

    @Override
    public Location save(Location location) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return save(conn, location);
        }
    }

    @Override
    public Location save(Connection conn, Location l) throws SQLException {
        String sql = """
                INSERT INTO location (vehicule_id, client_id, date_debut, date_fin, nombre_jours,
                    prix_par_jour_applique, taux_remise, montant_brut, montant_remise, montant_total, statut)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, l.getVehicule().getId());
            ps.setLong(2, l.getClient().getId());
            ps.setString(3, l.getDateDebut().toString());
            ps.setString(4, l.getDateFin().toString());
            ps.setLong(5, l.getNombreJours());
            ps.setBigDecimal(6, l.getPrixParJourApplique());
            ps.setBigDecimal(7, l.getTauxRemise());
            ps.setBigDecimal(8, l.getMontantBrut());
            ps.setBigDecimal(9, l.getMontantRemise());
            ps.setBigDecimal(10, l.getMontantTotal());
            ps.setString(11, l.getStatut().name());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    l.setId(keys.getLong(1));
                }
            }
        }
        return l;
    }

    @Override
    public void cloturer(Connection conn, Long locationId, LocalDate dateClotureReelle) throws SQLException {
        String sql = "UPDATE location SET statut = ?, date_cloture_reelle = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, StatutLocation.CLOTUREE.name());
            ps.setString(2, dateClotureReelle.toString());
            ps.setLong(3, locationId);
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Location l) throws SQLException {
        String sql = "UPDATE location SET statut = ?, date_cloture_reelle = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, l.getStatut().name());
            if (l.getDateClotureReelle() != null) {
                ps.setString(2, l.getDateClotureReelle().toString());
            } else {
                ps.setNull(2, Types.VARCHAR);
            }
            ps.setLong(3, l.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void deleteById(Long id) throws SQLException {
        String sql = "DELETE FROM location WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<Location> findById(Long id) throws SQLException {
        String sql = SELECT_JOIN + " WHERE l.id = ?";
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
    public List<Location> findAll() throws SQLException {
        String sql = SELECT_JOIN + " ORDER BY l.id DESC";
        List<Location> list = new ArrayList<>();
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
    public List<Location> findByStatut(StatutLocation statut) throws SQLException {
        String sql = SELECT_JOIN + " WHERE l.statut = ? ORDER BY l.id DESC";
        List<Location> list = new ArrayList<>();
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
    public long countByVehiculeId(Long vehiculeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM location WHERE vehicule_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, vehiculeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        }
    }

    @Override
    public long countByClientId(Long clientId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM location WHERE client_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        }
    }

    private Location mapRow(ResultSet rs) throws SQLException {
        Vehicule v = new Vehicule();
        v.setId(rs.getLong("vehicule_id"));
        v.setImmatriculation(rs.getString("immatriculation"));
        v.setMarque(rs.getString("marque"));
        v.setModele(rs.getString("modele"));
        v.setAnnee(rs.getInt("annee"));
        v.setCategorie(rs.getString("categorie"));
        v.setCarburant(rs.getString("carburant"));
        v.setPrixParJour(new BigDecimal(rs.getString("prix_par_jour")));
        v.setStatut(StatutVehicule.valueOf(rs.getString("v_statut")));

        Client c = new Client();
        c.setId(rs.getLong("client_id"));
        c.setCin(rs.getString("cin"));
        c.setNom(rs.getString("nom"));
        c.setPrenom(rs.getString("prenom"));
        c.setTelephone(rs.getString("telephone"));
        c.setEmail(rs.getString("email"));
        c.setNumeroPermis(rs.getString("numero_permis"));
        String di = rs.getString("date_inscription");
        c.setDateInscription(di != null && di.length() >= 10 ? LocalDate.parse(di.substring(0, 10)) : LocalDate.now());

        Location l = new Location();
        l.setId(rs.getLong("id"));
        l.setVehicule(v);
        l.setClient(c);
        l.setDateDebut(LocalDate.parse(rs.getString("date_debut").substring(0, 10)));
        l.setDateFin(LocalDate.parse(rs.getString("date_fin").substring(0, 10)));
        String dc = rs.getString("date_cloture_reelle");
        if (dc != null && dc.length() >= 10) {
            l.setDateClotureReelle(LocalDate.parse(dc.substring(0, 10)));
        }
        l.setNombreJours(rs.getLong("nombre_jours"));
        l.setPrixParJourApplique(new BigDecimal(rs.getString("prix_par_jour_applique")));
        l.setTauxRemise(new BigDecimal(rs.getString("taux_remise")));
        l.setMontantBrut(new BigDecimal(rs.getString("montant_brut")));
        l.setMontantRemise(new BigDecimal(rs.getString("montant_remise")));
        l.setMontantTotal(new BigDecimal(rs.getString("montant_total")));
        l.setStatut(StatutLocation.valueOf(rs.getString("statut")));
        return l;
    }
}
