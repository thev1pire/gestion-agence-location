package com.autoloc.controllers;

import com.autoloc.Main;
import com.autoloc.exceptions.BusinessException;
import com.autoloc.models.*;
import com.autoloc.utils.AlertUtil;
import com.autoloc.utils.DateTableCell;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.time.LocalDate;

public class LocationController {
    @FXML private ComboBox<Client> client;
    @FXML private ComboBox<Vehicule> vehicule;
    @FXML private DatePicker debut, fin;
    @FXML private Label duree, brut, remise, total, message;
    @FXML private RadioButton toutes, enCours, cloturees;
    @FXML private Button cloturer;
    @FXML private TableView<Location> table;
    @FXML private TableColumn<Location, Long> colId, colJours;
    @FXML private TableColumn<Location, String> colClient, colVehicule, colStatut;
    @FXML private TableColumn<Location, LocalDate> colDebut, colFin;
    @FXML private TableColumn<Location, BigDecimal> colRemise, colTotal;

    @FXML
    private void initialize() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colJours.setCellValueFactory(new PropertyValueFactory<>("nombreJours"));
        colDebut.setCellValueFactory(new PropertyValueFactory<>("dateDebut"));
        colFin.setCellValueFactory(new PropertyValueFactory<>("dateFin"));
        colDebut.setCellFactory(col -> new DateTableCell<>());
        colFin.setCellFactory(col -> new DateTableCell<>());
        colRemise.setCellValueFactory(new PropertyValueFactory<>("montantRemise"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("montantTotal"));
        colClient.setCellValueFactory(l -> new SimpleStringProperty(
                l.getValue().getClient().getNom() + " " + l.getValue().getClient().getPrenom()));
        colVehicule.setCellValueFactory(l -> new SimpleStringProperty(l.getValue().getVehicule().getImmatriculation()));
        colStatut.setCellValueFactory(l -> new SimpleStringProperty(
                l.getValue().getStatut() == StatutLocation.EN_COURS ? "En cours" : "Clôturée"));
        table.getSelectionModel().selectedItemProperty().addListener((obs, ancien, l) ->
                cloturer.setDisable(l == null || l.getStatut() != StatutLocation.EN_COURS));

        client.setConverter(new StringConverter<>() {
            public String toString(Client c) {
                return c == null ? "" : c.getNom() + " " + c.getPrenom() + " (" + c.getCin() + ")";
            }
            public Client fromString(String texte) { return null; }
        });
        vehicule.setConverter(new StringConverter<>() {
            public String toString(Vehicule v) {
                return v == null ? "" : v.getMarque() + " " + v.getModele() + " — "
                        + v.getImmatriculation() + " (" + v.getPrixParJour() + " DH/j)";
            }
            public Vehicule fromString(String texte) { return null; }
        });
        debut.setValue(LocalDate.now());
        fin.setValue(LocalDate.now().plusDays(1));
        vehicule.valueProperty().addListener((obs, ancien, v) -> calculer());
        debut.valueProperty().addListener((obs, ancien, date) -> calculer());
        fin.valueProperty().addListener((obs, ancien, date) -> calculer());
        try {
            client.getItems().setAll(Main.clientService.listerTous());
            chargerVehicules();
            filtrer();
        } catch (RuntimeException e) {
            AlertUtil.erreur(e);
        }
    }

    private void chargerVehicules() {
        vehicule.setValue(null);
        vehicule.getItems().setAll(Main.vehiculeService.listerDisponibles());
        calculer();
    }

    public void selectionnerVehicule(Vehicule selection) {
        for (Vehicule v : vehicule.getItems()) {
            if (v.getId().equals(selection.getId())) {
                vehicule.setValue(v);
                return;
            }
        }
        AlertUtil.avertir("Ce véhicule n’est plus disponible.");
    }

    private void calculer() {
        duree.setText("—");
        brut.setText("—");
        remise.setText("—");
        total.setText("—");
        message.getStyleClass().remove("erreur");
        if (vehicule.getValue() == null) {
            message.setText(vehicule.getItems().isEmpty() ? "Aucun véhicule disponible."
                    : "Choisissez un véhicule pour afficher le devis.");
            return;
        }
        try {
            DevisLocation devis = Main.locationService.calculerDevis(
                    vehicule.getValue(), debut.getValue(), fin.getValue());
            duree.setText(devis.getNombreJours() + " j × " + devis.getPrixParJour() + " DH");
            brut.setText(devis.getMontantBrut() + " DH");
            remise.setText(devis.getMontantRemise() + " DH");
            total.setText(devis.getMontantTotal() + " DH");
            message.setText(devis.getTauxRemise().signum() > 0
                    ? String.format("Remise de %.0f %% appliquée.", devis.getTauxRemise().movePointRight(2))
                    : "Aucune remise pour cette durée.");
        } catch (BusinessException e) {
            message.setText(e.getMessage());
            message.getStyleClass().add("erreur");
        }
    }

    @FXML
    private void creer() {
        Client c = client.getValue();
        Vehicule v = vehicule.getValue();
        try {
            Location location = Main.locationService.creerLocation(
                    c == null ? null : c.getId(), v == null ? null : v.getId(), debut.getValue(), fin.getValue());
            client.setValue(null);
            chargerVehicules();
            toutes.setSelected(true);
            filtrer();
            message.setText("Contrat n° " + location.getId() + " créé : " + location.getMontantTotal() + " DH.");
        } catch (RuntimeException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void filtrer() {
        table.getSelectionModel().clearSelection();
        try {
            if (enCours.isSelected()) {
                table.getItems().setAll(Main.locationService.listerEnCours());
            } else if (cloturees.isSelected()) {
                table.getItems().setAll(Main.locationService.listerCloturees());
            } else {
                table.getItems().setAll(Main.locationService.listerToutes());
            }
        } catch (RuntimeException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void cloturer() {
        Location l = table.getSelectionModel().getSelectedItem();
        if (l != null && AlertUtil.confirmer("Clôturer le contrat n° " + l.getId()
                + " et libérer le véhicule " + l.getVehicule().getImmatriculation() + " ?")) {
            try {
                Main.locationService.cloturerLocation(l.getId());
                chargerVehicules();
                filtrer();
                message.setText("Contrat n° " + l.getId() + " clôturé. Le véhicule est disponible.");
            } catch (RuntimeException e) {
                AlertUtil.erreur(e);
            }
        }
    }
}

