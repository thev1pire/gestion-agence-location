package com.autoloc.services;

import com.autoloc.models.Vehicule;

import java.util.List;

public interface VehiculeService {

    List<Vehicule> listerTous();

    List<Vehicule> listerDisponibles();

    Vehicule ajouterVehicule(Vehicule vehicule);

    Vehicule modifierVehicule(Vehicule vehicule);

    void supprimerVehicule(Long id);
}
