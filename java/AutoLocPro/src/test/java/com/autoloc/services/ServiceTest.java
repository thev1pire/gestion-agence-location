package com.autoloc.services;

import com.autoloc.dao.ClientDao;
import com.autoloc.dao.LocationDao;
import com.autoloc.dao.VehiculeDao;
import com.autoloc.exceptions.BusinessException;
import com.autoloc.models.*;
import com.autoloc.services.impl.LocationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Étape 2.3 (projet.pdf) : Suite complète des 10 tests unitaires JUnit 5 de la couche Service
 * sans interface graphique ni serveur externe.
 */
class ServiceTest {

    private LocationService locationService;
    private Vehicule daciaLogan;
    private Client clientAlami;

    private final Map<Long, Vehicule> vehiculeStore = new HashMap<>();
    private final Map<Long, Client> clientStore = new HashMap<>();
    private final Map<Long, Location> locationStore = new HashMap<>();
    private long locSeq = 1L;

    @BeforeEach
    void setUp() {
        vehiculeStore.clear();
        clientStore.clear();
        locationStore.clear();
        locSeq = 1L;

        daciaLogan = new Vehicule("12345-A-26", "Dacia", "Logan", 2024,
                "Berline", "Diesel", new BigDecimal("300.00"));
        daciaLogan.setId(1L);
        vehiculeStore.put(1L, daciaLogan);

        clientAlami = new Client("AB123456", "Alami", "Youssef",
                "0661223344", "y.alami@email.ma", "P-2019-88412");
        clientAlami.setId(1L);
        clientStore.put(1L, clientAlami);

        VehiculeDao fakeVehDao = new VehiculeDao() {
            @Override public Vehicule save(Vehicule v) { vehiculeStore.put(v.getId(), v); return v; }
            @Override public void update(Vehicule v) { vehiculeStore.put(v.getId(), v); }
            @Override public void deleteById(Long id) { vehiculeStore.remove(id); }
            @Override public Optional<Vehicule> findById(Long id) { return Optional.ofNullable(vehiculeStore.get(id)); }
            @Override public List<Vehicule> findAll() { return new ArrayList<>(vehiculeStore.values()); }
            @Override public List<Vehicule> findByStatut(StatutVehicule s) {
                return vehiculeStore.values().stream().filter(v -> v.getStatut() == s).collect(Collectors.toList());
            }
            @Override public boolean existsByImmatriculation(String im, Long ex) { return false; }
            @Override public void updateStatut(Connection c, Long id, StatutVehicule s) {
                Vehicule v = vehiculeStore.get(id);
                if (v != null) v.setStatut(s);
            }
        };

        ClientDao fakeCliDao = new ClientDao() {
            @Override public Client save(Client c) { clientStore.put(c.getId(), c); return c; }
            @Override public void update(Client c) { clientStore.put(c.getId(), c); }
            @Override public void deleteById(Long id) { clientStore.remove(id); }
            @Override public Optional<Client> findById(Long id) { return Optional.ofNullable(clientStore.get(id)); }
            @Override public List<Client> findAll() { return new ArrayList<>(clientStore.values()); }
            @Override public List<Client> search(String m) { return findAll(); }
            @Override public boolean existsByCinOrPermis(String cin, String p, Long ex) { return false; }
        };

        LocationDao fakeLocDao = new LocationDao() {
            @Override public Location save(Location l) { return save(null, l); }
            @Override public Location save(Connection c, Location l) {
                l.setId(locSeq++);
                locationStore.put(l.getId(), l);
                return l;
            }
            @Override public void cloturer(Connection c, Long id, LocalDate d) {
                Location l = locationStore.get(id);
                if (l != null) { l.setStatut(StatutLocation.CLOTUREE); l.setDateClotureReelle(d); }
            }
            @Override public void update(Location l) { locationStore.put(l.getId(), l); }
            @Override public void deleteById(Long id) { locationStore.remove(id); }
            @Override public Optional<Location> findById(Long id) { return Optional.ofNullable(locationStore.get(id)); }
            @Override public List<Location> findAll() { return new ArrayList<>(locationStore.values()); }
            @Override public List<Location> findByStatut(StatutLocation s) {
                return locationStore.values().stream().filter(l -> l.getStatut() == s).collect(Collectors.toList());
            }
            @Override public long countByVehiculeId(Long id) {
                return locationStore.values().stream().filter(l -> l.getVehicule().getId().equals(id)).count();
            }
            @Override public long countByClientId(Long id) {
                return locationStore.values().stream().filter(l -> l.getClient().getId().equals(id)).count();
            }
        };

        locationService = new LocationServiceImpl(fakeLocDao, fakeVehDao, fakeCliDao, false);
    }

    @Test
    @DisplayName("TEST-01 : Calcul sans remise pour une durée de 5 jours")
    void test01_calculCourteDuree_SansRemise() {
        DevisLocation devis = locationService.calculerDevis(
                daciaLogan, LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 6));
        assertEquals(5, devis.getNombreJours());
        assertFalse(devis.isRemiseAppliquee());
        assertEquals(new BigDecimal("1500.00"), devis.getMontantTotal());
    }

    @Test
    @DisplayName("TEST-02 : Seuil exact de 7 jours -> aucune remise (la règle impose > 7 jours)")
    void test02_calcul7JoursExacts_SansRemise() {
        DevisLocation devis = locationService.calculerDevis(
                daciaLogan, LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 8));
        assertEquals(7, devis.getNombreJours());
        assertFalse(devis.isRemiseAppliquee());
        assertEquals(new BigDecimal("2100.00"), devis.getMontantTotal());
    }

    @Test
    @DisplayName("TEST-03 : Durée de 10 jours (> 7 j) -> remise automatique de 10 % appliquée")
    void test03_calcul10Jours_Remise10Pourcent() {
        DevisLocation devis = locationService.calculerDevis(
                daciaLogan, LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 11));
        assertEquals(10, devis.getNombreJours());
        assertTrue(devis.isRemiseAppliquee());
        assertEquals(new BigDecimal("3000.00"), devis.getMontantBrut());
        assertEquals(new BigDecimal("300.00"), devis.getMontantRemise());
        assertEquals(new BigDecimal("2700.00"), devis.getMontantTotal());
    }

    @Test
    @DisplayName("TEST-04 : Dates identiques (dateFin == dateDebut) -> BusinessException ERR-04")
    void test04_datesIdentiques_LeveBusinessException() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
                locationService.calculerDevis(daciaLogan, LocalDate.of(2026, 5, 5), LocalDate.of(2026, 5, 5)));
        assertEquals("ERR-04", ex.getCodeErreur());
    }

    @Test
    @DisplayName("TEST-05 : Dates inversées (dateFin < dateDebut) -> BusinessException ERR-04")
    void test05_datesInversees_LeveBusinessException() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
                locationService.calculerDevis(daciaLogan, LocalDate.of(2026, 5, 12), LocalDate.of(2026, 5, 5)));
        assertEquals("ERR-04", ex.getCodeErreur());
    }

    @Test
    @DisplayName("TEST-06 : Création de location valide -> statut véhicule passe à LOUE")
    void test06_creerLocation_PasseVehiculeALoue() {
        Location loc = locationService.creerLocation(1L, 1L,
                LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 11));
        assertEquals(StatutLocation.EN_COURS, loc.getStatut());
        assertEquals(new BigDecimal("2700.00"), loc.getMontantTotal());
        assertEquals(StatutVehicule.LOUE, daciaLogan.getStatut());
    }

    @Test
    @DisplayName("TEST-07 : Tentative de louer un véhicule déjà LOUE -> BusinessException ERR-06")
    void test07_doubleLocation_BloqueeParBusinessException() {
        locationService.creerLocation(1L, 1L, LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 4));
        BusinessException ex = assertThrows(BusinessException.class, () ->
                locationService.creerLocation(1L, 1L, LocalDate.of(2026, 5, 5), LocalDate.of(2026, 5, 9)));
        assertEquals("ERR-06", ex.getCodeErreur());
    }

    @Test
    @DisplayName("TEST-08 : Clôture d'une location -> véhicule revient automatiquement à DISPONIBLE")
    void test08_cloturerLocation_RemetVehiculeDisponible() {
        Location loc = locationService.creerLocation(1L, 1L, LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 4));
        Location cloturee = locationService.cloturerLocation(loc.getId());
        assertEquals(StatutLocation.CLOTUREE, cloturee.getStatut());
        assertNotNull(cloturee.getDateClotureReelle());
        assertEquals(StatutVehicule.DISPONIBLE, daciaLogan.getStatut());
    }

    @Test
    @DisplayName("TEST-09 : Double clôture interdite -> BusinessException ERR-07")
    void test09_doubleCloture_LeveBusinessException() {
        Location loc = locationService.creerLocation(1L, 1L, LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 4));
        locationService.cloturerLocation(loc.getId());
        BusinessException ex = assertThrows(BusinessException.class, () ->
                locationService.cloturerLocation(loc.getId()));
        assertEquals("ERR-07", ex.getCodeErreur());
    }

    @Test
    @DisplayName("TEST-10 : Relocation du véhicule autorisée après clôture")
    void test10_relocationApresCloture_Reussit() {
        Location loc1 = locationService.creerLocation(1L, 1L, LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 4));
        locationService.cloturerLocation(loc1.getId());
        Location loc2 = locationService.creerLocation(1L, 1L, LocalDate.of(2026, 5, 10), LocalDate.of(2026, 5, 15));
        assertEquals(StatutLocation.EN_COURS, loc2.getStatut());
        assertEquals(StatutVehicule.LOUE, daciaLogan.getStatut());
    }
}
