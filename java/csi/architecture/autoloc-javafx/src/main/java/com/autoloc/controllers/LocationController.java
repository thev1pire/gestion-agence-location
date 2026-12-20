package com.autoloc.controllers;

import com.autoloc.dao.impl.ClientDaoImpl;
import com.autoloc.dao.impl.LocationDaoImpl;
import com.autoloc.dao.impl.VehiculeDaoImpl;
import com.autoloc.exceptions.BusinessException;
import com.autoloc.models.Client;
import com.autoloc.models.DevisLocation;
import com.autoloc.models.Location;
import com.autoloc.models.Vehicule;
import com.autoloc.services.ClientService;
import com.autoloc.services.LocationService;
import com.autoloc.services.VehiculeService;
import com.autoloc.services.impl.ClientServiceImpl;
import com.autoloc.services.impl.LocationServiceImpl;
import com.autoloc.services.impl.VehiculeServiceImpl;
import com.autoloc.utils.AlertUtil;
import com.autoloc.utils.SceneManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;

/**
 * Étape 3.2 : Contrôleur de l'Écran 3 — Création & Clôture de Location (`views/location_view.fxml`).
 * Aucune règle de calcul dans ce contrôleur : tout est délégué à LocationService.
 */
public class LocationController {

    private final VehiculeService vehiculeService =
            new VehiculeServiceImpl(new VehiculeDaoImpl(), new LocationDaoImpl());
    private final ClientService clientService =
            new ClientServiceImpl(new ClientDaoImpl(), new LocationDaoImpl());
    private final LocationService locationService =
            new LocationServiceImpl(new LocationDaoImpl(), new VehiculeDaoImpl(), new ClientDaoImpl());

    @FXML private ComboBox<Client> cmbClient;
    @FXML private ComboBox<Vehicule> cmbVehicule;
    @FXML private DatePicker dpDateDebut;
    @FXML private DatePicker dpDateFin;
    @FXML private Label lblApercuMontant;
    @FXML private TableView<Location> tableLocations;

    @FXML
    public void initialize() {
        chargerDonnees();
    }

    @FXML
    private void onCalculerApercu() {
        try {
            DevisLocation devis = locationService.calculerDevis(
                    cmbVehicule.getValue(), dpDateDebut.getValue(), dpDateFin.getValue());
            String remiseTxt = devis.isRemiseAppliquee() ? " (Remise -10% appliquée)" : "";
            lblApercuMontant.setText(devis.getNombreJours() + " j — Total : "
                    + devis.getMontantTotal() + " DH" + remiseTxt);
        } catch (BusinessException e) {
            lblApercuMontant.setText("⚠ " + e.getMessage());
        }
    }

    @FXML
    private void onCreerLocation() {
        Client client = cmbClient.getValue();
        Vehicule vehicule = cmbVehicule.getValue();
        try {
            Location loc = locationService.creerLocation(
                    client != null ? client.getId() : null,
                    vehicule != null ? vehicule.getId() : null,
                    dpDateDebut.getValue(),
                    dpDateFin.getValue()
            );
            chargerDonnees();
            AlertUtil.showSuccess("Location enregistrée",
                    "Contrat #" + loc.getId() + " créé. Montant total : " + loc.getMontantTotal() + " DH.");
        } catch (BusinessException e) {
            AlertUtil.showWarning("Création refusée [" + e.getCodeErreur() + "]", e.getMessage());
        }
    }

    @FXML
    private void onCloturerLocation() {
        Location selected = tableLocations.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("Sélection requise", "Veuillez sélectionner une location en cours à clôturer.");
            return;
        }
        boolean confirmed = AlertUtil.showConfirmation("Clôture de location",
                "Confirmer la clôture du contrat #" + selected.getId() + " et le retour du véhicule ?");
        if (!confirmed) return;

        try {
            locationService.cloturerLocation(selected.getId());
            chargerDonnees();
            AlertUtil.showSuccess("Location clôturée",
                    "La location est clôturée et le véhicule est de nouveau DISPONIBLE.");
        } catch (BusinessException e) {
            AlertUtil.showWarning("Clôture refusée [" + e.getCodeErreur() + "]", e.getMessage());
        }
    }

    private void chargerDonnees() {
        if (cmbClient != null) {
            cmbClient.setItems(FXCollections.observableArrayList(clientService.listerTous()));
        }
        if (cmbVehicule != null) {
            cmbVehicule.setItems(FXCollections.observableArrayList(vehiculeService.listerTous()));
        }
        if (tableLocations != null) {
            tableLocations.setItems(FXCollections.observableArrayList(locationService.listerToutes()));
        }
    }

    @FXML private void goToHome()      { SceneManager.switchTo("home.fxml"); }
    @FXML private void goToVehicules() { SceneManager.switchTo("vehicule_view.fxml"); }
    @FXML private void goToClients()   { SceneManager.switchTo("client_view.fxml"); }
}
