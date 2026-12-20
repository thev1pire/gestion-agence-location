package com.autoloc.controllers;

import com.autoloc.dao.impl.LocationDaoImpl;
import com.autoloc.dao.impl.VehiculeDaoImpl;
import com.autoloc.exceptions.BusinessException;
import com.autoloc.models.Vehicule;
import com.autoloc.services.VehiculeService;
import com.autoloc.services.impl.VehiculeServiceImpl;
import com.autoloc.utils.AlertUtil;
import com.autoloc.utils.SceneManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.util.List;

/**
 * Étape 3.2 : Contrôleur de l'Écran 1 — Catalogue des Véhicules (`views/vehicule_view.fxml`).
 * Délègue toute validation et persistance à VehiculeService.
 */
public class VehiculeController {

    private final VehiculeService vehiculeService =
            new VehiculeServiceImpl(new VehiculeDaoImpl(), new LocationDaoImpl());

    @FXML private TableView<Vehicule> tableVehicules;
    @FXML private CheckBox chkDisponiblesUniquement;
    @FXML private TextField txtImmatriculation;
    @FXML private TextField txtMarque;
    @FXML private TextField txtModele;
    @FXML private TextField txtPrixParJour;

    @FXML
    public void initialize() {
        rafraichirTable();
    }

    @FXML
    private void onFiltrerDisponibles() {
        rafraichirTable();
    }

    @FXML
    private void onAjouterVehicule() {
        try {
            BigDecimal prix = new BigDecimal(txtPrixParJour.getText().trim());
            Vehicule v = new Vehicule(
                    txtImmatriculation.getText().trim(),
                    txtMarque.getText().trim(),
                    txtModele.getText().trim(),
                    2025,
                    "Berline",
                    "Diesel",
                    prix
            );
            vehiculeService.ajouterVehicule(v);
            rafraichirTable();
            AlertUtil.showSuccess("Succès", "Véhicule ajouté au catalogue (Statut : DISPONIBLE).");
        } catch (NumberFormatException e) {
            AlertUtil.showWarning("Saisie invalide", "Veuillez saisir un prix journalier numérique valide.");
        } catch (BusinessException e) {
            AlertUtil.showWarning("Validation [" + e.getCodeErreur() + "]", e.getMessage());
        }
    }

    @FXML
    private void onSupprimerVehicule() {
        Vehicule selected = tableVehicules.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("Sélection requise", "Veuillez sélectionner un véhicule à supprimer.");
            return;
        }
        try {
            vehiculeService.supprimerVehicule(selected.getId());
            rafraichirTable();
            AlertUtil.showSuccess("Succès", "Véhicule supprimé du parc.");
        } catch (BusinessException e) {
            AlertUtil.showWarning("Suppression bloquée [" + e.getCodeErreur() + "]", e.getMessage());
        }
    }

    private void rafraichirTable() {
        List<Vehicule> liste = (chkDisponiblesUniquement != null && chkDisponiblesUniquement.isSelected())
                ? vehiculeService.listerDisponibles()
                : vehiculeService.listerTous();
        if (tableVehicules != null) {
            tableVehicules.setItems(FXCollections.observableArrayList(liste));
        }
    }

    @FXML private void goToHome()      { SceneManager.switchTo("home.fxml"); }
    @FXML private void goToClients()   { SceneManager.switchTo("client_view.fxml"); }
    @FXML private void goToLocations() { SceneManager.switchTo("location_view.fxml"); }
}
