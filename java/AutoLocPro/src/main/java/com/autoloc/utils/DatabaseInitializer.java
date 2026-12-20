package com.autoloc.utils;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/**
 * Initialise automatiquement les 3 tables (`vehicule`, `client`, `location`)
 * ainsi qu'un jeu de données de démonstration si la base est vide (SQLite ou MySQL).
 */
public final class DatabaseInitializer {

    private static boolean initialized = false;

    private DatabaseInitializer() {
    }

    public static synchronized void initIfNeeded() {
        if (initialized) {
            return;
        }
        boolean sqlite = DBConnection.isSqlite();
        String autoId = sqlite ? "INTEGER PRIMARY KEY AUTOINCREMENT" : "BIGINT AUTO_INCREMENT PRIMARY KEY";
        String fkType = sqlite ? "INTEGER" : "BIGINT";

        String ddlVehicule = """
                CREATE TABLE IF NOT EXISTS vehicule (
                    id              %s,
                    immatriculation VARCHAR(20)    NOT NULL UNIQUE,
                    marque          VARCHAR(50)    NOT NULL,
                    modele          VARCHAR(50)    NOT NULL,
                    annee           INT            NOT NULL,
                    categorie       VARCHAR(30)    NOT NULL,
                    carburant       VARCHAR(20)    NOT NULL,
                    prix_par_jour   DECIMAL(10, 2) NOT NULL CHECK (prix_par_jour > 0),
                    statut          VARCHAR(20)    NOT NULL DEFAULT 'DISPONIBLE'
                                    CHECK (statut IN ('DISPONIBLE', 'LOUE'))
                )
                """.formatted(autoId);

        String ddlClient = """
                CREATE TABLE IF NOT EXISTS client (
                    id               %s,
                    cin              VARCHAR(20)  NOT NULL UNIQUE,
                    nom              VARCHAR(60)  NOT NULL,
                    prenom           VARCHAR(60)  NOT NULL,
                    telephone        VARCHAR(20)  NOT NULL,
                    email            VARCHAR(100) NULL,
                    numero_permis    VARCHAR(30)  NOT NULL UNIQUE,
                    date_inscription DATE         NOT NULL
                )
                """.formatted(autoId);

        String ddlLocation = """
                CREATE TABLE IF NOT EXISTS location (
                    id                     %s,
                    vehicule_id            %s             NOT NULL,
                    client_id              %s             NOT NULL,
                    date_debut             DATE           NOT NULL,
                    date_fin               DATE           NOT NULL,
                    date_cloture_reelle    DATE           NULL,
                    nombre_jours           INT            NOT NULL CHECK (nombre_jours >= 1),
                    prix_par_jour_applique DECIMAL(10, 2) NOT NULL,
                    taux_remise            DECIMAL(5, 2)  NOT NULL DEFAULT 0.00,
                    montant_brut           DECIMAL(10, 2) NOT NULL,
                    montant_remise         DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
                    montant_total          DECIMAL(10, 2) NOT NULL,
                    statut                 VARCHAR(20)    NOT NULL DEFAULT 'EN_COURS'
                                           CHECK (statut IN ('EN_COURS', 'CLOTUREE')),
                    CONSTRAINT fk_location_vehicule FOREIGN KEY (vehicule_id)
                        REFERENCES vehicule(id) ON DELETE RESTRICT,
                    CONSTRAINT fk_location_client FOREIGN KEY (client_id)
                        REFERENCES client(id) ON DELETE RESTRICT,
                    CONSTRAINT chk_location_dates CHECK (date_fin > date_debut)
                )
                """.formatted(autoId, fkType, fkType);

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement()) {
            st.execute(ddlVehicule);
            st.execute(ddlClient);
            st.execute(ddlLocation);

            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM vehicule")) {
                if (rs.next() && rs.getLong(1) == 0) {
                    seedDemoData(st);
                }
            }
            initialized = true;
        } catch (SQLException e) {
            System.err.println("Avertissement initialisation BDD : " + e.getMessage());
        }
    }

    private static void seedDemoData(Statement st) throws SQLException {
        String today = LocalDate.now().toString();
        String dStart1 = LocalDate.now().minusDays(2).toString();
        String dEnd1 = LocalDate.now().plusDays(3).toString();
        String dStart2 = LocalDate.now().minusDays(3).toString();
        String dEnd2 = LocalDate.now().plusDays(7).toString();

        st.executeUpdate("""
                INSERT INTO vehicule (immatriculation, marque, modele, annee, categorie, carburant, prix_par_jour, statut) VALUES
                ('12345-A-26', 'Dacia', 'Logan', 2024, 'Berline', 'Diesel', 300.00, 'DISPONIBLE'),
                ('67890-B-26', 'Renault', 'Clio 5', 2024, 'Citadine', 'Essence', 350.00, 'LOUE'),
                ('11223-D-26', 'Peugeot', '2008', 2025, 'SUV', 'Diesel', 500.00, 'DISPONIBLE'),
                ('44556-E-26', 'Volkswagen', 'Golf 8', 2024, 'Berline', 'Diesel', 600.00, 'LOUE'),
                ('77889-A-26', 'Peugeot', '208', 2023, 'Citadine', 'Essence', 320.00, 'DISPONIBLE'),
                ('99001-B-26', 'Dacia', 'Duster', 2024, 'SUV', 'Diesel', 450.00, 'DISPONIBLE')
                """);

        st.executeUpdate("""
                INSERT INTO client (cin, nom, prenom, telephone, email, numero_permis, date_inscription) VALUES
                ('AB123456', 'Alami', 'Youssef', '06 61 22 33 44', 'y.alami@email.ma', 'P-2019-88412', '%s'),
                ('BK789012', 'Idrissi', 'Sara', '06 62 45 78 90', 'sara.idrissi@email.ma', 'P-2020-34109', '%s'),
                ('CD345678', 'Bennani', 'Karim', '06 63 11 98 22', 'k.bennani@email.ma', 'P-2018-19204', '%s'),
                ('EF901234', 'Tazi', 'Salma', '06 64 80 15 63', 'salma.tazi@email.ma', 'P-2021-55721', '%s')
                """.formatted(today, today, today, today));

        st.executeUpdate("""
                INSERT INTO location (vehicule_id, client_id, date_debut, date_fin, date_cloture_reelle,
                    nombre_jours, prix_par_jour_applique, taux_remise, montant_brut, montant_remise, montant_total, statut) VALUES
                (2, 1, '%s', '%s', NULL, 5, 350.00, 0.00, 1750.00, 0.00, 1750.00, 'EN_COURS'),
                (4, 2, '%s', '%s', NULL, 10, 600.00, 0.10, 6000.00, 600.00, 5400.00, 'EN_COURS')
                """.formatted(dStart1, dEnd1, dStart2, dEnd2));
    }
}
