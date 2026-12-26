package com.autoloc.controllers;

import com.autoloc.Main;
import com.autoloc.models.Client;
import com.autoloc.models.Location;
import com.autoloc.utils.AlertUtil;
import com.autoloc.utils.DateTableCell;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;

public class ClientController {
    @FXML private TextField recherche, cin, nom, prenom, telephone, permis, email;
    @FXML private Label titre, activite;
    @FXML private Button supprimer, valider;
    @FXML private TableView<Client> table;
    @FXML private TableColumn<Client, String> colCin, colNom, colPrenom, colTelephone, colPermis, colEmail;
    @FXML private TableColumn<Client, LocalDate> colDate;

    @FXML
    private void initialize() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        colCin.setCellValueFactory(new PropertyValueFactory<>("cin"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colPermis.setCellValueFactory(new PropertyValueFactory<>("numeroPermis"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateInscription"));
        colDate.setCellFactory(col -> new DateTableCell<>());

        table.getSelectionModel().selectedItemProperty().addListener((obs, ancien, client) -> remplir(client));
        recherche.textProperty().addListener((obs, ancien, texte) -> charger());
        charger();
    }

    private void charger() {
        try {
            table.getSelectionModel().clearSelection();
            table.getItems().setAll(Main.clientService.rechercher(recherche.getText()));
        } catch (RuntimeException e) {
            AlertUtil.erreur(e);
        }
    }

    private void remplir(Client c) {
        supprimer.setDisable(c == null);
        titre.setText(c == null ? "Nouveau client" : "Fiche client");
        valider.setText(c == null ? "Ajouter" : "Modifier");
        cin.setText(c == null ? "" : c.getCin());
        nom.setText(c == null ? "" : c.getNom());
        prenom.setText(c == null ? "" : c.getPrenom());
        telephone.setText(c == null ? "" : c.getTelephone());
        permis.setText(c == null ? "" : c.getNumeroPermis());
        email.setText(c == null ? "" : c.getEmail());
        activite.setText("");
        if (c != null) {
            try {
                int nombre = 0;
                for (Location l : Main.locationService.listerToutes()) {
                    if (l.getClient().getId().equals(c.getId())) {
                        nombre++;
                    }
                }
                activite.setText("Locations : " + nombre);
            } catch (RuntimeException e) {
                AlertUtil.erreur(e);
            }
        }
    }

    @FXML
    private void nouveau() {
        table.getSelectionModel().clearSelection();
        remplir(null);
        cin.requestFocus();
    }

    @FXML
    private void enregistrer() {
        Client selection = table.getSelectionModel().getSelectedItem();
        Client c = new Client();
        c.setCin(cin.getText());
        c.setNom(nom.getText());
        c.setPrenom(prenom.getText());
        c.setTelephone(telephone.getText());
        c.setNumeroPermis(permis.getText());
        c.setEmail(email.getText());
        try {
            if (selection == null) {
                Main.clientService.ajouterClient(c);
            } else {
                c.setId(selection.getId());
                c.setDateInscription(selection.getDateInscription());
                Main.clientService.modifierClient(c);
            }
            nouveau();
            if (recherche.getText().isEmpty()) {
                charger();
            } else {
                recherche.clear();
            }
        } catch (RuntimeException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void supprimer() {
        Client c = table.getSelectionModel().getSelectedItem();
        if (c != null && AlertUtil.confirmer("Supprimer " + c.getNom() + " " + c.getPrenom() + " ?")) {
            try {
                Main.clientService.supprimerClient(c.getId());
                charger();
            } catch (RuntimeException e) {
                AlertUtil.erreur(e);
            }
        }
    }
}

