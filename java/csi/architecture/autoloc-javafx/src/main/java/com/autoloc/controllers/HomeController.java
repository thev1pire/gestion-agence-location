package com.autoloc.controllers;

import com.autoloc.dao.impl.ClientDaoImpl;
import com.autoloc.dao.impl.LocationDaoImpl;
import com.autoloc.dao.impl.VehiculeDaoImpl;
import com.autoloc.services.LocationService;
import com.autoloc.services.VehiculeService;
import com.autoloc.services.impl.LocationServiceImpl;
import com.autoloc.services.impl.VehiculeServiceImpl;
import com.autoloc.utils.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Étape 3.2 : Contrôleur de l'écran d'accueil (`views/home.fxml`).
 * Règle respectée : aucun SQL, aucune règle métier — appelle uniquement les Services.
 */
public class HomeController {

    private final VehiculeService vehiculeService =
            new VehiculeServiceImpl(new VehiculeDaoImpl(), new LocationDaoImpl());
    private final LocationService locationService =
            new LocationServiceImpl(new LocationDaoImpl(), new VehiculeDaoImpl(), new ClientDaoImpl());

    @FXML private Label lblTotalVehicules;
    @FXML private Label lblVehiculesDisponibles;
    @FXML private Label lblLocationsEnCours;

    @FXML
    public void initialize() {
        int total = vehiculeService.listerTous().size();
        int dispo = vehiculeService.listerDisponibles().size();
        int enCours = locationService.listerEnCours().size();

        if (lblTotalVehicules != null) lblTotalVehicules.setText(String.valueOf(total));
        if (lblVehiculesDisponibles != null) lblVehiculesDisponibles.setText(String.valueOf(dispo));
        if (lblLocationsEnCours != null) lblLocationsEnCours.setText(String.valueOf(enCours));
    }

    @FXML private void goToVehicules() { SceneManager.switchTo("vehicule_view.fxml"); }
    @FXML private void goToClients()   { SceneManager.switchTo("client_view.fxml"); }
    @FXML private void goToLocations() { SceneManager.switchTo("location_view.fxml"); }
}
