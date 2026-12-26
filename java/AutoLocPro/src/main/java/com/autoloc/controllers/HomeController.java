package com.autoloc.controllers;

import com.autoloc.Main;
import com.autoloc.models.Location;
import com.autoloc.models.Vehicule;
import com.autoloc.utils.DateTableCell;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class HomeController {
    @FXML private Label date, total, disponibles, loues, clients, revenu, titreLocations;
    @FXML private TableView<Vehicule> parc;
    @FXML private TableColumn<Vehicule, String> modele, immat, prix;
    @FXML private TableView<Location> contrats;
    @FXML private TableColumn<Location, String> client, voiture;
    @FXML private TableColumn<Location, LocalDate> retour;

    @FXML
    private void initialize() {
        date.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy")));
        parc.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        contrats.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        modele.setCellValueFactory(v -> new SimpleStringProperty(
                v.getValue().getMarque() + " " + v.getValue().getModele()));
        immat.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().getImmatriculation()));
        prix.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().getPrixParJour() + " DH"));

        client.setCellValueFactory(l -> new SimpleStringProperty(
                l.getValue().getClient().getNom() + " " + l.getValue().getClient().getPrenom()));
        voiture.setCellValueFactory(l -> new SimpleStringProperty(
                l.getValue().getVehicule().getMarque() + " " + l.getValue().getVehicule().getModele()));
        retour.setCellValueFactory(new PropertyValueFactory<>("dateFin"));
        retour.setCellFactory(col -> new DateTableCell<>());

        try {
            parc.getItems().setAll(Main.vehiculeService.listerDisponibles());
            contrats.getItems().setAll(Main.locationService.listerEnCours());
            int nombre = Main.vehiculeService.listerTous().size();
            total.setText(String.valueOf(nombre));
            disponibles.setText(String.valueOf(parc.getItems().size()));
            loues.setText(String.valueOf(nombre - parc.getItems().size()));
            clients.setText(String.valueOf(Main.clientService.listerTous().size()));
            revenu.setText(String.format("%,.2f DH", Main.locationService.calculerChiffreAffairesTotal()));
            titreLocations.setText("Locations en cours (" + contrats.getItems().size() + ")");
        } catch (RuntimeException e) {
            e.printStackTrace();
            date.setText("Base indisponible. Vérifiez la connexion et les tables.");
            date.getStyleClass().add("erreur");
        }
    }
}

