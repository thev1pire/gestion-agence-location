package com.autoloc.utils;

import com.autoloc.controllers.LocationController;
import com.autoloc.controllers.VehiculeController;
import com.autoloc.models.Vehicule;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;

import java.io.IOException;

public class SceneManager {
    @FXML private BorderPane cadre;
    @FXML private Button accueil, vehicules, clients, locations;
    private Button actif;

    @FXML
    private void initialize() {
        afficherAccueil();
    }

    // Le bandeau et le menu restent en place quand on change de page.
    private FXMLLoader afficher(String fichier, Button bouton) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/" + fichier));
        try {
            cadre.setCenter(loader.load());
            if (actif != null) {
                actif.getStyleClass().remove("actif");
            }
            actif = bouton;
            actif.getStyleClass().add("actif");
            return loader;
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.avertir("Impossible de charger " + fichier);
            return null;
        }
    }

    @FXML private void afficherAccueil() {
        afficher("home.fxml", accueil);
    }

    @FXML private void afficherClients() {
        afficher("client_view.fxml", clients);
    }

    @FXML private void afficherVehicules() {
        FXMLLoader loader = afficher("vehicule_view.fxml", vehicules);
        if (loader != null) {
            VehiculeController controller = loader.getController();
            controller.setSceneManager(this);
        }
    }

    @FXML private void afficherLocations() {
        afficher("location_view.fxml", locations);
    }

    public void louer(Vehicule vehicule) {
        FXMLLoader loader = afficher("location_view.fxml", locations);
        if (loader != null) {
            LocationController controller = loader.getController();
            controller.selectionnerVehicule(vehicule);
        }
    }
}

