package com.autoloc.dao.impl;

import com.autoloc.dao.ClientDao;
import com.autoloc.models.Client;
import com.autoloc.utils.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Étape 1.4 : Implémentation JDBC de ClientDao (PreparedStatement + try-with-resources).
 */
public class ClientDaoImpl implements ClientDao {

    /** Caractère d'échappement des jokers LIKE ('%' et '_') dans la recherche. */
    private static final char ECHAPPEMENT_LIKE = '!';

    @Override
    public Client save(Client c) throws SQLException {
        String sql = """
                INSERT INTO client (cin, nom, prenom, telephone, email, numero_permis, date_inscription)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getCin());
            ps.setString(2, c.getNom());
            ps.setString(3, c.getPrenom());
            ps.setString(4, c.getTelephone());
            ps.setString(5, c.getEmail());
            ps.setString(6, c.getNumeroPermis());
            ps.setString(7, c.getDateInscription().toString());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    c.setId(keys.getLong(1));
                }
            }
        }
        return c;
    }

    @Override
    public void update(Client c) throws SQLException {
        String sql = """
                UPDATE client
                SET cin = ?, nom = ?, prenom = ?, telephone = ?, email = ?, numero_permis = ?, date_inscription = ?
                WHERE id = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getCin());
            ps.setString(2, c.getNom());
            ps.setString(3, c.getPrenom());
            ps.setString(4, c.getTelephone());
            ps.setString(5, c.getEmail());
            ps.setString(6, c.getNumeroPermis());
            ps.setString(7, c.getDateInscription().toString());
            ps.setLong(8, c.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void deleteById(Long id) throws SQLException {
        String sql = "DELETE FROM client WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<Client> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM client WHERE id = ?";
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
    public List<Client> findAll() throws SQLException {
        String sql = "SELECT * FROM client ORDER BY nom, prenom";
        List<Client> list = new ArrayList<>();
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
    public List<Client> search(String motCle) throws SQLException {
        String sql = """
                SELECT * FROM client
                WHERE LOWER(nom) LIKE ? ESCAPE '!'
                   OR LOWER(prenom) LIKE ? ESCAPE '!'
                   OR LOWER(cin) LIKE ? ESCAPE '!'
                   OR LOWER(telephone) LIKE ? ESCAPE '!'
                ORDER BY nom, prenom
                """;
        String pattern = "%" + echapperLike(motCle) + "%";
        List<Client> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public boolean existsByCinOrPermis(String cin, String numeroPermis, Long excludeId) throws SQLException {
        String sql = excludeId == null
                ? "SELECT COUNT(*) FROM client WHERE UPPER(cin) = UPPER(?) OR UPPER(numero_permis) = UPPER(?)"
                : "SELECT COUNT(*) FROM client WHERE (UPPER(cin) = UPPER(?) OR UPPER(numero_permis) = UPPER(?)) AND id <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cin);
            ps.setString(2, numeroPermis);
            if (excludeId != null) {
                ps.setLong(3, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        }
    }

    /**
     * Prépare un mot-clé pour LIKE : minuscules, suppression des espaces de bord
     * et neutralisation des jokers SQL '%' et '_' (un mot-clé est une sous-chaîne littérale).
     */
    private static String echapperLike(String motCle) {
        String needle = motCle == null ? "" : motCle.trim().toLowerCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder(needle.length());
        for (char c : needle.toCharArray()) {
            if (c == ECHAPPEMENT_LIKE || c == '%' || c == '_') {
                sb.append(ECHAPPEMENT_LIKE);
            }
            sb.append(c);
        }
        return sb.toString();
    }

    private Client mapRow(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setId(rs.getLong("id"));
        c.setCin(rs.getString("cin"));
        c.setNom(rs.getString("nom"));
        c.setPrenom(rs.getString("prenom"));
        c.setTelephone(rs.getString("telephone"));
        c.setEmail(rs.getString("email"));
        c.setNumeroPermis(rs.getString("numero_permis"));
        c.setDateInscription(lireDateObligatoire(rs, "date_inscription"));
        return c;
    }

    /**
     * Convertit une colonne DATE (TEXT 'YYYY-MM-DD' en SQLite, DATE en MySQL) en LocalDate.
     * Lève SQLException plutôt que d'inventer une date si la valeur est absente ou corrompue.
     */
    private static LocalDate lireDateObligatoire(ResultSet rs, String colonne) throws SQLException {
        String valeur = rs.getString(colonne);
        if (valeur == null || valeur.isBlank()) {
            throw new SQLException("Valeur DATE absente dans la colonne " + colonne);
        }
        String texte = valeur.length() >= 10 ? valeur.substring(0, 10) : valeur;
        try {
            return LocalDate.parse(texte);
        } catch (DateTimeParseException e) {
            throw new SQLException("Valeur DATE invalide dans la colonne " + colonne + " : " + valeur, e);
        }
    }
}
