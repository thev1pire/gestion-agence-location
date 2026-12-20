package com.autoloc.services;

import com.autoloc.models.Vehicule;

import java.util.List;

/**
 * Étape 2.1 : Interface Service pour la gestion du parc automobile.
 */
public interface VehiculeService {

    List<Vehicule> listerTous();

    List<Vehicule> listerDisponibles();

    Vehicule ajouterVehicule(Vehicule vehicule);

    Vehicule modifierVehicule(Vehicule vehicule);

    void supprimerVehicule(Long id);
}
