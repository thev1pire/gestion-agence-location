package com.autoloc.dao.impl;

import com.autoloc.dao.LocationDao;
import com.autoloc.models.*;
import com.autoloc.utils.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Étape 1.4 : Implémentation JDBC de LocationDao (supporte les transactions partagées).
 *
 * Les méthodes {@link #save(Connection, Location)} et
 * {@link #cloturer(Connection, Long, LocalDate)} utilisent la connexion fournie par le
 * Service sans la fermer ni la valider : le commit/rollback appartient au Service.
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
        String sql = """
                UPDATE location
                SET vehicule_id = ?, client_id = ?, date_debut = ?, date_fin = ?, date_cloture_reelle = ?,
                    nombre_jours = ?, prix_par_jour_applique = ?, taux_remise = ?, montant_brut = ?,
                    montant_remise = ?, montant_total = ?, statut = ?
                WHERE id = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, l.getVehicule().getId());
            ps.setLong(2, l.getClient().getId());
            ps.setString(3, l.getDateDebut().toString());
            ps.setString(4, l.getDateFin().toString());
            if (l.getDateClotureReelle() != null) {
                ps.setString(5, l.getDateClotureReelle().toString());
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.setLong(6, l.getNombreJours());
            ps.setBigDecimal(7, l.getPrixParJourApplique());
            ps.setBigDecimal(8, l.getTauxRemise());
            ps.setBigDecimal(9, l.getMontantBrut());
            ps.setBigDecimal(10, l.getMontantRemise());
            ps.setBigDecimal(11, l.getMontantTotal());
            ps.setString(12, l.getStatut().name());
            ps.setLong(13, l.getId());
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
        c.setDateInscription(lireDateObligatoire(rs, "date_inscription"));

        Location l = new Location();
        l.setId(rs.getLong("id"));
        l.setVehicule(v);
        l.setClient(c);
        l.setDateDebut(lireDateObligatoire(rs, "date_debut"));
        l.setDateFin(lireDateObligatoire(rs, "date_fin"));
        l.setDateClotureReelle(lireDateFacultative(rs, "date_cloture_reelle"));
        l.setNombreJours(rs.getLong("nombre_jours"));
        l.setPrixParJourApplique(new BigDecimal(rs.getString("prix_par_jour_applique")));
        l.setTauxRemise(new BigDecimal(rs.getString("taux_remise")));
        l.setMontantBrut(new BigDecimal(rs.getString("montant_brut")));
        l.setMontantRemise(new BigDecimal(rs.getString("montant_remise")));
        l.setMontantTotal(new BigDecimal(rs.getString("montant_total")));
        l.setStatut(StatutLocation.valueOf(rs.getString("statut")));
        return l;
    }

    /**
     * Convertit une colonne DATE obligatoire en LocalDate.
     * Lève SQLException plutôt que d'inventer une date si la valeur est absente ou corrompue.
     */
    private static LocalDate lireDateObligatoire(ResultSet rs, String colonne) throws SQLException {
        String valeur = rs.getString(colonne);
        if (valeur == null || valeur.isBlank()) {
            throw new SQLException("Valeur DATE absente dans la colonne " + colonne);
        }
        return parserDate(valeur, colonne);
    }

    /**
     * Convertit une colonne DATE nullable (ex. date_cloture_reelle) en LocalDate ou null.
     */
    private static LocalDate lireDateFacultative(ResultSet rs, String colonne) throws SQLException {
        String valeur = rs.getString(colonne);
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        return parserDate(valeur, colonne);
    }

    private static LocalDate parserDate(String valeur, String colonne) throws SQLException {
        String texte = valeur.length() >= 10 ? valeur.substring(0, 10) : valeur;
        try {
            return LocalDate.parse(texte);
        } catch (DateTimeParseException e) {
            throw new SQLException("Valeur DATE invalide dans la colonne " + colonne + " : " + valeur, e);
        }
    }
}
