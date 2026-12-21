package com.autoloc.utils;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Étape 1.3 : Gestionnaire centralisé de connexion JDBC (lit `resources/db.properties`).
 * Compatible nativement avec MySQL 8 et SQLite 3.
 */
public final class DBConnection {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                throw new IllegalStateException("Fichier db.properties introuvable dans src/main/resources/");
            }
            PROPERTIES.load(input);
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Impossible de lire db.properties : " + e.getMessage());
        }
    }

    private DBConnection() {
    }

    public static String getUrl() {
        return PROPERTIES.getProperty("db.url", "").trim();
    }

    public static boolean isSqlite() {
        return getUrl().startsWith("jdbc:sqlite:");
    }

    public static Connection getConnection() throws SQLException {
        String url = getUrl();
        String user = PROPERTIES.getProperty("db.user", "").trim();
        String pass = PROPERTIES.getProperty("db.password", "");

        Connection conn = isSqlite()
                ? DriverManager.getConnection(url)
                : DriverManager.getConnection(url, user, pass);

        if (isSqlite()) {
            try (Statement st = conn.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON;");
            } catch (SQLException e) {
                conn.close();
                throw e;
            }
        }
        return conn;
    }
}
