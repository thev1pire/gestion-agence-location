package com.autoloc.services;

import com.autoloc.models.DevisLocation;
import com.autoloc.models.Location;
import com.autoloc.models.Vehicule;

import java.time.LocalDate;
import java.util.List;

/**
 * Étape 2.1 : Interface Service pour la gestion des locations et tarifications.
 */
public interface LocationService {

    DevisLocation calculerDevis(Vehicule vehicule, LocalDate dateDebut, LocalDate dateFin);

    Location creerLocation(Long clientId, Long vehiculeId, LocalDate dateDebut, LocalDate dateFin);

    Location cloturerLocation(Long locationId);

    List<Location> listerToutes();

    List<Location> listerEnCours();
}
