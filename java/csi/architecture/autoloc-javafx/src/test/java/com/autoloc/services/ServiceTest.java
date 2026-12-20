package com.autoloc.services;

import com.autoloc.exceptions.BusinessException;
import com.autoloc.models.DevisLocation;
import com.autoloc.models.Vehicule;
import com.autoloc.services.impl.LocationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Étape 2.3 (projet.pdf) : Tests unitaires de la couche Service sans interface graphique.
 * Vérifie les calculs, la remise > 7 jours et les levées de BusinessException.
 */
class ServiceTest {

    private LocationService locationService;
    private Vehicule daciaLogan;

    @BeforeEach
    void setUp() {
        locationService = new LocationServiceImpl(null, null, null);
        daciaLogan = new Vehicule("12345-A-26", "Dacia", "Logan", 2024,
                "Berline", "Diesel", new BigDecimal("300.00"));
    }

    @Test
    void calculerDevis_5Jours_SansRemise() {
        DevisLocation devis = locationService.calculerDevis(
                daciaLogan, LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 6));

        assertEquals(5, devis.getNombreJours());
        assertFalse(devis.isRemiseAppliquee());
        assertEquals(new BigDecimal("1500.00"), devis.getMontantTotal());
    }

    @Test
    void calculerDevis_7JoursExacts_SansRemise() {
        DevisLocation devis = locationService.calculerDevis(
                daciaLogan, LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 8));

        assertEquals(7, devis.getNombreJours());
        assertFalse(devis.isRemiseAppliquee());
        assertEquals(new BigDecimal("2100.00"), devis.getMontantTotal());
    }

    @Test
    void calculerDevis_10Jours_RemiseAutomatique10Pourcent() {
        DevisLocation devis = locationService.calculerDevis(
                daciaLogan, LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 11));

        assertEquals(10, devis.getNombreJours());
        assertTrue(devis.isRemiseAppliquee());
        assertEquals(new BigDecimal("3000.00"), devis.getMontantBrut());
        assertEquals(new BigDecimal("300.00"), devis.getMontantRemise());
        assertEquals(new BigDecimal("2700.00"), devis.getMontantTotal());
    }

    @Test
    void calculerDevis_DateFinEgaleDateDebut_LeveBusinessException() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
                locationService.calculerDevis(daciaLogan,
                        LocalDate.of(2026, 5, 5), LocalDate.of(2026, 5, 5)));

        assertEquals("ERR-04", ex.getCodeErreur());
    }

    @Test
    void calculerDevis_DateFinAvantDateDebut_LeveBusinessException() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
                locationService.calculerDevis(daciaLogan,
                        LocalDate.of(2026, 5, 10), LocalDate.of(2026, 5, 5)));

        assertEquals("ERR-04", ex.getCodeErreur());
    }
}
