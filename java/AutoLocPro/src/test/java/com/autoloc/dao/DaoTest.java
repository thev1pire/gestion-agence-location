package com.autoloc.dao;

import com.autoloc.dao.impl.ClientDaoImpl;
import com.autoloc.dao.impl.LocationDaoImpl;
import com.autoloc.dao.impl.VehiculeDaoImpl;
import com.autoloc.models.Client;
import com.autoloc.models.Location;
import com.autoloc.models.StatutLocation;
import com.autoloc.models.StatutVehicule;
import com.autoloc.models.Vehicule;
import com.autoloc.utils.DBConnection;
import com.autoloc.utils.DatabaseInitializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Étape 1.5 (projet.pdf) : Tests JUnit 5 de la couche DAO sur les VRAIES implémentations JDBC
 * (VehiculeDaoImpl, ClientDaoImpl, LocationDaoImpl) et la vraie base SQLite/MySQL.
 *
 * Ces tests sont exécutés automatiquement par `mvn test` (contrairement à l'ancien main()).
 * Chaque test :
 *  - utilise des clés réservées (ZZ-TEST-001, ZZTESTCIN01, P-ZZ-TEST-001) pour ne jamais
 *    toucher aux données de démonstration ;
 *  - nettoie ses lignes avant et après exécution (même en cas d'échec) via un nettoyage JDBC
 *    indépendant des DAO testés.
 */
class DaoTest {

    private static final String IMMAT_TEST = "ZZ-TEST-001";
    private static final String CIN_TEST = "ZZTESTCIN01";
    private static final String PERMIS_TEST = "P-ZZ-TEST-001";
    private static final String CIN_DATE_INVALIDE = "ZZDATEBAD01";
    private static final String PERMIS_DATE_INVALIDE = "P-ZZDATEBAD01";

    private static VehiculeDao vehiculeDao;
    private static ClientDao clientDao;
    private static LocationDao locationDao;

    @BeforeAll
    static void initialiserBaseEtDaos() {
        DatabaseInitializer.initIfNeeded();
        vehiculeDao = new VehiculeDaoImpl();
        clientDao = new ClientDaoImpl();
        locationDao = new LocationDaoImpl();
    }

    @BeforeEach
    void nettoyerAvantTest() throws SQLException {
        nettoyerDonneesDeTest();
    }

    @AfterEach
    void nettoyerApresTest() throws SQLException {
        nettoyerDonneesDeTest();
    }

    @Test
    @DisplayName("TEST-01 : VehiculeDao réel — CRUD complet, filtres statut et unicité d'immatriculation")
    void test01_vehiculeDaoJdbc() throws SQLException {
        Vehicule v = new Vehicule(IMMAT_TEST, "Renault", "Mégane", 2025,
                "Berline", "Diesel", new BigDecimal("420.00"));

        // save + clé générée
        vehiculeDao.save(v);
        assertNotNull(v.getId(), "save() doit renseigner l'identifiant généré");

        // findById + mapping
        Vehicule relu = vehiculeDao.findById(v.getId()).orElseThrow();
        assertEquals(IMMAT_TEST, relu.getImmatriculation());
        assertEquals("Renault", relu.getMarque());
        assertEquals("Mégane", relu.getModele());
        assertEquals(2025, relu.getAnnee());
        assertEquals("Berline", relu.getCategorie());
        assertEquals("Diesel", relu.getCarburant());
        assertEquals(0, new BigDecimal("420.00").compareTo(relu.getPrixParJour()));
        assertEquals(StatutVehicule.DISPONIBLE, relu.getStatut());

        // findAll / findByStatut
        assertTrue(vehiculeDao.findAll().stream().anyMatch(x -> v.getId().equals(x.getId())));
        assertTrue(vehiculeDao.findByStatut(StatutVehicule.DISPONIBLE).stream()
                .anyMatch(x -> v.getId().equals(x.getId())));
        assertTrue(vehiculeDao.findByStatut(StatutVehicule.LOUE).stream()
                .noneMatch(x -> v.getId().equals(x.getId())));

        // existsByImmatriculation : surcharge UML, excludeId et insensibilité à la casse
        assertTrue(vehiculeDao.existsByImmatriculation(IMMAT_TEST));
        assertTrue(vehiculeDao.existsByImmatriculation(IMMAT_TEST, null));
        assertFalse(vehiculeDao.existsByImmatriculation(IMMAT_TEST, v.getId()),
                "Le véhicule ne doit pas se détecter lui-même avec excludeId");
        assertTrue(vehiculeDao.existsByImmatriculation(IMMAT_TEST.toLowerCase(), Long.MAX_VALUE));

        // update complet (toutes les colonnes, y compris le statut)
        relu.setMarque("Peugeot");
        relu.setModele("308");
        relu.setAnnee(2024);
        relu.setPrixParJour(new BigDecimal("450.00"));
        relu.setStatut(StatutVehicule.LOUE);
        vehiculeDao.update(relu);

        Vehicule maj = vehiculeDao.findById(v.getId()).orElseThrow();
        assertEquals("Peugeot", maj.getMarque());
        assertEquals("308", maj.getModele());
        assertEquals(2024, maj.getAnnee());
        assertEquals(0, new BigDecimal("450.00").compareTo(maj.getPrixParJour()));
        assertEquals(StatutVehicule.LOUE, maj.getStatut(),
                "update() doit persister tous les champs modifiables, dont le statut");

        // updateStatut avec la connexion fournie par l'appelant
        try (Connection conn = DBConnection.getConnection()) {
            vehiculeDao.updateStatut(conn, v.getId(), StatutVehicule.DISPONIBLE);
        }
        assertEquals(StatutVehicule.DISPONIBLE,
                vehiculeDao.findById(v.getId()).orElseThrow().getStatut());

        // deleteById
        vehiculeDao.deleteById(v.getId());
        assertTrue(vehiculeDao.findById(v.getId()).isEmpty());
    }

    @Test
    @DisplayName("TEST-02 : ClientDao réel — CRUD complet, recherche (jokers échappés) et unicité CIN/permis")
    void test02_clientDaoJdbc() throws SQLException {
        Client c = new Client(CIN_TEST, "AlaouiTest", "NadiaTest", "0699001122",
                "nadia.test@email.ma", PERMIS_TEST);

        // save + clé générée
        clientDao.save(c);
        assertNotNull(c.getId(), "save() doit renseigner l'identifiant généré");

        // findById + mapping
        Client relu = clientDao.findById(c.getId()).orElseThrow();
        assertEquals(CIN_TEST, relu.getCin());
        assertEquals("AlaouiTest", relu.getNom());
        assertEquals("NadiaTest", relu.getPrenom());
        assertEquals("0699001122", relu.getTelephone());
        assertEquals("nadia.test@email.ma", relu.getEmail());
        assertEquals(PERMIS_TEST, relu.getNumeroPermis());
        assertEquals(c.getDateInscription(), relu.getDateInscription());

        // findAll
        assertTrue(clientDao.findAll().stream().anyMatch(x -> c.getId().equals(x.getId())));

        // search : nom, prénom, CIN, téléphone, null et jokers littéraux
        assertTrue(contientClient(clientDao.search("AlaouiTest"), c.getId()));
        assertTrue(contientClient(clientDao.search("nadia"), c.getId()));
        assertTrue(contientClient(clientDao.search(CIN_TEST), c.getId()));
        assertTrue(contientClient(clientDao.search("0699001122"), c.getId()));
        assertTrue(contientClient(clientDao.search(null), c.getId()),
                "search(null) doit retourner tous les clients");
        assertFalse(contientClient(clientDao.search("%"), c.getId()),
                "% doit être recherché comme un caractère littéral");
        assertFalse(contientClient(clientDao.search("_"), c.getId()),
                "_ doit être recherché comme un caractère littéral");
        assertFalse(contientClient(clientDao.search("!"), c.getId()),
                "! (caractère d'échappement) doit être recherché comme un littéral");

        // existsByCinOrPermis : surcharge UML, excludeId et insensibilité à la casse
        assertTrue(clientDao.existsByCinOrPermis(CIN_TEST, PERMIS_TEST));
        assertTrue(clientDao.existsByCinOrPermis(CIN_TEST, "AUTRE-PERMIS", null));
        assertTrue(clientDao.existsByCinOrPermis("AUTRE-CIN", PERMIS_TEST, null));
        assertFalse(clientDao.existsByCinOrPermis(CIN_TEST, PERMIS_TEST, c.getId()),
                "Le client ne doit pas se détecter lui-même avec excludeId");
        assertTrue(clientDao.existsByCinOrPermis(CIN_TEST.toLowerCase(), PERMIS_TEST.toLowerCase(), Long.MAX_VALUE));

        // update complet (toutes les colonnes, y compris la date d'inscription)
        LocalDate nouvelleDateInscription = LocalDate.of(2025, 9, 1);
        relu.setNom("AlaouiModifie");
        relu.setTelephone("0611223344");
        relu.setEmail("nadia.modifiee@email.ma");
        relu.setDateInscription(nouvelleDateInscription);
        clientDao.update(relu);

        Client maj = clientDao.findById(c.getId()).orElseThrow();
        assertEquals("AlaouiModifie", maj.getNom());
        assertEquals("0611223344", maj.getTelephone());
        assertEquals("nadia.modifiee@email.ma", maj.getEmail());
        assertEquals(nouvelleDateInscription, maj.getDateInscription());

        // deleteById
        clientDao.deleteById(c.getId());
        assertTrue(clientDao.findById(c.getId()).isEmpty());
    }

    @Test
    @DisplayName("TEST-03 : LocationDao réel — jointures, transactions commit/rollback et FK RESTRICT")
    void test03_locationDaoTransactionsEtIntegriteJdbc() throws SQLException {
        Vehicule v = new Vehicule(IMMAT_TEST, "Renault", "Mégane", 2025,
                "Berline", "Diesel", new BigDecimal("450.00"));
        Client c = new Client(CIN_TEST, "AlaouiTest", "NadiaTest", "0699001122",
                "nadia.test@email.ma", PERMIS_TEST);
        vehiculeDao.save(v);
        clientDao.save(c);

        Location loc = construireLocation(v, c, LocalDate.now(), LocalDate.now().plusDays(5));

        // 1) Ouverture de location dans une transaction JDBC (miroir de LocationServiceImpl.creerLocation)
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                locationDao.save(conn, loc);
                vehiculeDao.updateStatut(conn, v.getId(), StatutVehicule.LOUE);
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
        assertNotNull(loc.getId(), "save(conn, location) doit renseigner l'identifiant généré");
        assertEquals(StatutVehicule.LOUE, vehiculeDao.findById(v.getId()).orElseThrow().getStatut(),
                "commit doit persister le passage du véhicule à LOUE");

        // 2) findById avec jointure (location + véhicule + client)
        Location relue = locationDao.findById(loc.getId()).orElseThrow();
        assertEquals(CIN_TEST, relue.getClient().getCin());
        assertEquals(IMMAT_TEST, relue.getVehicule().getImmatriculation());
        assertEquals(v.getId(), relue.getVehicule().getId());
        assertEquals(c.getId(), relue.getClient().getId());
        assertEquals(5, relue.getNombreJours());
        assertEquals(0, new BigDecimal("2250.00").compareTo(relue.getMontantTotal()));
        assertEquals(StatutLocation.EN_COURS, relue.getStatut());

        // 3) findAll / findByStatut / countBy...
        assertTrue(locationDao.findAll().stream().anyMatch(x -> loc.getId().equals(x.getId())));
        assertTrue(locationDao.findByStatut(StatutLocation.EN_COURS).stream()
                .anyMatch(x -> loc.getId().equals(x.getId())));
        assertTrue(locationDao.findByStatut(StatutLocation.CLOTUREE).stream()
                .noneMatch(x -> loc.getId().equals(x.getId())));
        assertTrue(locationDao.countByVehiculeId(v.getId()) >= 1);
        assertTrue(locationDao.countByClientId(c.getId()) >= 1);

        // 4) Intégrité référentielle : ON DELETE RESTRICT
        assertThrows(SQLException.class, () -> vehiculeDao.deleteById(v.getId()),
                "La FK RESTRICT doit empêcher la suppression d'un véhicule lié à une location");
        assertThrows(SQLException.class, () -> clientDao.deleteById(c.getId()),
                "La FK RESTRICT doit empêcher la suppression d'un client lié à une location");

        // 5) Clôture dans une transaction JDBC (miroir de LocationServiceImpl.cloturerLocation)
        LocalDate dateCloture = LocalDate.now();
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                locationDao.cloturer(conn, loc.getId(), dateCloture);
                vehiculeDao.updateStatut(conn, v.getId(), StatutVehicule.DISPONIBLE);
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
        Location cloturee = locationDao.findById(loc.getId()).orElseThrow();
        assertEquals(StatutLocation.CLOTUREE, cloturee.getStatut());
        assertEquals(dateCloture, cloturee.getDateClotureReelle());
        assertEquals(StatutVehicule.DISPONIBLE, vehiculeDao.findById(v.getId()).orElseThrow().getStatut());
        assertTrue(locationDao.findByStatut(StatutLocation.CLOTUREE).stream()
                .anyMatch(x -> loc.getId().equals(x.getId())));

        // 6) update() complet de LocationDao (statut, clôture et montants)
        LocalDate autreDate = dateCloture.minusDays(1);
        BigDecimal nouveauTotal = new BigDecimal("2200.00");
        cloturee.setDateClotureReelle(autreDate);
        cloturee.setMontantTotal(nouveauTotal);
        locationDao.update(cloturee);

        Location maj = locationDao.findById(loc.getId()).orElseThrow();
        assertEquals(autreDate, maj.getDateClotureReelle());
        assertEquals(StatutLocation.CLOTUREE, maj.getStatut());
        assertEquals(0, nouveauTotal.compareTo(maj.getMontantTotal()));

        // 7) rollback : une location non validée ne doit pas exister en base
        Location locAnnulee = construireLocation(v, c, LocalDate.now(), LocalDate.now().plusDays(3));
        Long idAnnule;
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                locationDao.save(conn, locAnnulee);
                idAnnule = locAnnulee.getId();
                conn.rollback();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
        assertNotNull(idAnnule);
        assertTrue(locationDao.findById(idAnnule).isEmpty(),
                "rollback doit annuler l'insertion de la location");

        // 8) deleteById() des 3 DAO après suppression de la location liée
        locationDao.deleteById(loc.getId());
        assertTrue(locationDao.findById(loc.getId()).isEmpty());
        vehiculeDao.deleteById(v.getId());
        assertTrue(vehiculeDao.findById(v.getId()).isEmpty());
        clientDao.deleteById(c.getId());
        assertTrue(clientDao.findById(c.getId()).isEmpty());
    }

    @Test
    @DisplayName("TEST-04 : ClientDao réel — une date corrompue en base lève SQLException (aucune date inventée)")
    void test04_dateInvalideEnBaseLeveSqlException() throws SQLException {
        assumeTrue(DBConnection.isSqlite(),
                "Test SQLite : MySQL refuse déjà une date invalide à l'insertion (mode strict)");

        Long id;
        String sqlInsert = """
                INSERT INTO client (cin, nom, prenom, telephone, email, numero_permis, date_inscription)
                VALUES (?, 'Test', 'DateInvalide', '0600000000', NULL, ?, 'pas-une-date')
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, CIN_DATE_INVALIDE);
            ps.setString(2, PERMIS_DATE_INVALIDE);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                assertTrue(keys.next(), "L'insertion de test doit générer une clé");
                id = keys.getLong(1);
            }
        }

        SQLException ex = assertThrows(SQLException.class, () -> clientDao.findById(id),
                "mapRow() doit rejeter une date invalide au lieu de renvoyer LocalDate.now()");
        assertTrue(ex.getMessage().contains("date_inscription"),
                "Le message doit citer la colonne fautive, reçu : " + ex.getMessage());
    }

    /**
     * Construit une entité Location complète (normalement calculée par LocationService)
     * pour tester le DAO seul, sans règles métier.
     */
    private static Location construireLocation(Vehicule v, Client c, LocalDate debut, LocalDate fin) {
        long jours = ChronoUnit.DAYS.between(debut, fin);
        BigDecimal prix = v.getPrixParJour();
        BigDecimal brut = prix.multiply(BigDecimal.valueOf(jours)).setScale(2, RoundingMode.HALF_UP);

        Location loc = new Location();
        loc.setVehicule(v);
        loc.setClient(c);
        loc.setDateDebut(debut);
        loc.setDateFin(fin);
        loc.setNombreJours(jours);
        loc.setPrixParJourApplique(prix);
        loc.setTauxRemise(BigDecimal.ZERO.setScale(2));
        loc.setMontantBrut(brut);
        loc.setMontantRemise(BigDecimal.ZERO.setScale(2));
        loc.setMontantTotal(brut);
        loc.setStatut(StatutLocation.EN_COURS);
        return loc;
    }

    /**
     * Supprime par JDBC les lignes réservées aux tests (locations d'abord à cause des FK RESTRICT,
     * puis véhicule et clients). N'utilise pas les DAO testés afin que le nettoyage reste fiable
     * même si un test échoue.
     */
    private static void nettoyerDonneesDeTest() throws SQLException {
        String deleteLocations = """
                DELETE FROM location
                WHERE vehicule_id IN (SELECT id FROM vehicule WHERE UPPER(immatriculation) = UPPER(?))
                   OR client_id IN (SELECT id FROM client WHERE UPPER(cin) IN (UPPER(?), UPPER(?)))
                """;
        String deleteVehicules = "DELETE FROM vehicule WHERE UPPER(immatriculation) = UPPER(?)";
        String deleteClients = "DELETE FROM client WHERE UPPER(cin) IN (UPPER(?), UPPER(?))";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(deleteLocations)) {
                ps.setString(1, IMMAT_TEST);
                ps.setString(2, CIN_TEST);
                ps.setString(3, CIN_DATE_INVALIDE);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(deleteVehicules)) {
                ps.setString(1, IMMAT_TEST);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(deleteClients)) {
                ps.setString(1, CIN_TEST);
                ps.setString(2, CIN_DATE_INVALIDE);
                ps.executeUpdate();
            }
        }
    }

    private static boolean contientClient(List<Client> clients, Long id) {
        return clients.stream().anyMatch(x -> id.equals(x.getId()));
    }
}
