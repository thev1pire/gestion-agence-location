package com.autoloc.controllers;

import com.autoloc.dao.impl.ClientDaoImpl;
import com.autoloc.dao.impl.LocationDaoImpl;
import com.autoloc.dao.impl.VehiculeDaoImpl;
import com.autoloc.exceptions.BusinessException;
import com.autoloc.models.*;
import com.autoloc.services.ClientService;
import com.autoloc.services.LocationService;
import com.autoloc.services.VehiculeService;
import com.autoloc.services.impl.ClientServiceImpl;
import com.autoloc.services.impl.LocationServiceImpl;
import com.autoloc.services.impl.VehiculeServiceImpl;
import com.autoloc.utils.AlertUtil;
import com.autoloc.utils.SceneManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Étape 3.2 : Contrôleur de l'Écran 3 — Création, Simulateur Temps Réel & Clôture de Location (`views/location_view.fxml`).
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
    @FXML private CheckBox chkComboDispo;
    @FXML private DatePicker dpDateDebut;
    @FXML private DatePicker dpDateFin;

    @FXML private Label lblDevisJours;
    @FXML private Label lblDevisBrut;
    @FXML private Label lblDevisRemise;
    @FXML private Label lblDevisTotal;
    @FXML private Label lblDevisMessage;

    @FXML private ComboBox<String> cmbFiltreStatut;
    @FXML private TableView<Location> tableLocations;
    @FXML private TableColumn<Location, String> colId;
    @FXML private TableColumn<Location, String> colClient;
    @FXML private TableColumn<Location, String> colVehicule;
    @FXML private TableColumn<Location, String> colPeriode;
    @FXML private TableColumn<Location, String> colJours;
    @FXML private TableColumn<Location, String> colRemise;
    @FXML private TableColumn<Location, String> colTotal;
    @FXML private TableColumn<Location, String> colStatut;

    @FXML
    public void initialize() {
        dpDateDebut.setValue(LocalDate.now());
        dpDateFin.setValue(LocalDate.now().plusDays(10));

        cmbFiltreStatut.setItems(FXCollections.observableArrayList("En cours", "Clôturées", "Toutes"));
        cmbFiltreStatut.getSelectionModel().select("Toutes");

        colId.setCellValueFactory(d -> new SimpleStringProperty("#" + d.getValue().getId()));
        colClient.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getClient().getNomComplet()));
        colVehicule.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getVehicule().getMarque() + " " + d.getValue().getVehicule().getModele()
                        + " (" + d.getValue().getVehicule().getImmatriculation() + ")"));
        colPeriode.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getDateDebut() + " → " + d.getValue().getDateFin()));
        colJours.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreJours() + " j"));
        colRemise.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getMontantRemise().doubleValue() > 0
                        ? "-10% (-" + d.getValue().getMontantRemise() + " DH)"
                        : "Aucune"));
        colTotal.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMontantTotal() + " DH"));
        colStatut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatut().name()));

        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label pill = new Label("EN_COURS".equals(item) ? "● EN COURS" : "✓ CLÔTURÉE");
                    pill.getStyleClass().add("EN_COURS".equals(item) ? "badge-encours" : "badge-cloturee");
                    setGraphic(pill);
                    setText(null);
                }
            }
        });

        chargerTout();
    }

    @FXML
    private void onToggleVehiculesDispo() {
        chargerVehiculesCombo();
        onActualiserDevis();
    }

    @FXML
    public void onActualiserDevis() {
        Vehicule v = cmbVehicule.getValue();
        LocalDate debut = dpDateDebut.getValue();
        LocalDate fin = dpDateFin.getValue();

        try {
            DevisLocation devis = locationService.calculerDevis(v, debut, fin);
            lblDevisJours.setText(devis.getNombreJours() + " jour(s) × " + devis.getPrixParJour() + " DH");
            lblDevisBrut.setText(devis.getMontantBrut() + " DH");
            lblDevisRemise.setText(devis.isRemiseAppliquee()
                    ? "- " + devis.getMontantRemise() + " DH (-10% appliquée !)"
                    : "0.00 DH (remise auto dès 8 jours)");
            lblDevisTotal.setText(devis.getMontantTotal() + " DH");

            if (v != null && v.getStatut() == StatutVehicule.LOUE) {
                lblDevisMessage.setText("⚠ Ce véhicule est déjà LOUÉ (création bloquée par BusinessException ERR-06).");
                lblDevisMessage.setStyle("-fx-text-fill: #b91c1c; -fx-font-weight: bold;");
            } else if (devis.isRemiseAppliquee()) {
                lblDevisMessage.setText("✓ Durée > 7 jours : remise automatique de 10 % appliquée !");
                lblDevisMessage.setStyle("-fx-text-fill: #047857; -fx-font-weight: bold;");
            } else {
                lblDevisMessage.setText("✓ Dates cohérentes et véhicule disponible.");
                lblDevisMessage.setStyle("-fx-text-fill: #334155;");
            }
        } catch (BusinessException e) {
            lblDevisJours.setText("—");
            lblDevisBrut.setText("—");
            lblDevisRemise.setText("—");
            lblDevisTotal.setText("0.00 DH");
            lblDevisMessage.setText("⚠ " + e.getMessage());
            lblDevisMessage.setStyle("-fx-text-fill: #b91c1c; -fx-font-weight: bold;");
        }
    }

    @FXML
    private void onCreerLocation() {
        Client c = cmbClient.getValue();
        Vehicule v = cmbVehicule.getValue();
        try {
            Location creee = locationService.creerLocation(
                    c != null ? c.getId() : null,
                    v != null ? v.getId() : null,
                    dpDateDebut.getValue(),
                    dpDateFin.getValue()
            );
            chargerTout();
            AlertUtil.showSuccess("Contrat de location créé",
                    "Contrat #" + creee.getId() + " enregistré.\n"
                            + "Le véhicule est passé automatiquement à « LOUÉ ».\n"
                            + "Montant total : " + creee.getMontantTotal() + " DH.");
        } catch (BusinessException e) {
            AlertUtil.showWarning("Création refusée [" + e.getCodeErreur() + "]", e.getMessage());
        }
    }

    @FXML
    private void onCloturerLocation() {
        Location sel = tableLocations.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.showWarning("Sélection requise", "Veuillez sélectionner une location dans le tableau ci-dessous.");
            return;
        }
        if (sel.getStatut() == StatutLocation.EN_COURS) {
            boolean ok = AlertUtil.showConfirmation("Confirmation de clôture",
                    "Clôturer le contrat #" + sel.getId() + " (" + sel.getClient().getNomComplet() + ") ?\n"
                            + "Le véhicule " + sel.getVehicule().getMarque() + " " + sel.getVehicule().getModele()
                            + " reviendra automatiquement au statut « DISPONIBLE ».");
            if (!ok) return;
        }
        try {
            Location cloturee = locationService.cloturerLocation(sel.getId());
            chargerTout();
            AlertUtil.showSuccess("Location clôturée",
                    "Le contrat #" + cloturee.getId() + " est désormais CLÔTURÉ.\n"
                            + "Le véhicule est de nouveau DISPONIBLE dans le catalogue.");
        } catch (BusinessException e) {
            AlertUtil.showWarning("Clôture refusée [" + e.getCodeErreur() + "]", e.getMessage());
        }
    }

    @FXML
    private void onFiltrerLocations() {
        rafraichirTableLocations();
    }

    private void chargerTout() {
        List<Client> clients = clientService.listerTous();
        cmbClient.setItems(FXCollections.observableArrayList(clients));
        if (!clients.isEmpty() && cmbClient.getValue() == null) {
            cmbClient.getSelectionModel().selectFirst();
        }
        chargerVehiculesCombo();
        onActualiserDevis();
        rafraichirTableLocations();
    }

    private void chargerVehiculesCombo() {
        List<Vehicule> vehs = (chkComboDispo != null && chkComboDispo.isSelected())
                ? vehiculeService.listerDisponibles()
                : vehiculeService.listerTous();
        cmbVehicule.setItems(FXCollections.observableArrayList(vehs));
        vehs.stream().filter(Vehicule::estDisponible).findFirst()
                .ifPresentOrElse(v -> cmbVehicule.setValue(v), () -> {
                    if (!vehs.isEmpty()) cmbVehicule.getSelectionModel().selectFirst();
                });
    }

    private void rafraichirTableLocations() {
        String f = cmbFiltreStatut.getValue();
        List<Location> locs;
        if ("En cours".equals(f)) {
            locs = locationService.listerEnCours();
        } else if ("Clôturées".equals(f)) {
            locs = locationService.listerCloturees();
        } else {
            locs = locationService.listerToutes();
        }
        tableLocations.setItems(FXCollections.observableArrayList(locs));
    }

    @FXML private void goToHome()      { SceneManager.switchTo("home.fxml"); }
    @FXML private void goToVehicules() { SceneManager.switchTo("vehicule_view.fxml"); }
    @FXML private void goToClients()   { SceneManager.switchTo("client_view.fxml"); }
    @FXML private void goToLocations() { SceneManager.switchTo("location_view.fxml"); }
}
