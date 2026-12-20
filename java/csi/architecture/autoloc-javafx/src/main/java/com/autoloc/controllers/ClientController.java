package com.autoloc.controllers;

import com.autoloc.dao.impl.ClientDaoImpl;
import com.autoloc.dao.impl.LocationDaoImpl;
import com.autoloc.exceptions.BusinessException;
import com.autoloc.models.Client;
import com.autoloc.services.ClientService;
import com.autoloc.services.impl.ClientServiceImpl;
import com.autoloc.utils.AlertUtil;
import com.autoloc.utils.SceneManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * Étape 3.2 : Contrôleur de l'Écran 2 — Gestion des Clients (`views/client_view.fxml`).
 */
public class ClientController {

    private final ClientService clientService =
            new ClientServiceImpl(new ClientDaoImpl(), new LocationDaoImpl());

    @FXML private TableView<Client> tableClients;
    @FXML private TextField txtRecherche;
    @FXML private TextField txtCin;
    @FXML private TextField txtNom;
    @FXML private TextField txtPrenom;
    @FXML private TextField txtTelephone;
    @FXML private TextField txtEmail;
    @FXML private TextField txtPermis;

    @FXML
    public void initialize() {
        rafraichirTable();
    }

    @FXML
    private void onRechercher() {
        String motCle = txtRecherche != null ? txtRecherche.getText() : "";
        tableClients.setItems(FXCollections.observableArrayList(clientService.rechercher(motCle)));
    }

    @FXML
    private void onAjouterClient() {
        try {
            Client c = new Client(
                    txtCin.getText().trim(),
                    txtNom.getText().trim(),
                    txtPrenom.getText().trim(),
                    txtTelephone.getText().trim(),
                    txtEmail.getText().trim(),
                    txtPermis.getText().trim()
            );
            clientService.ajouterClient(c);
            rafraichirTable();
            AlertUtil.showSuccess("Succès", "Client enregistré avec succès.");
        } catch (BusinessException e) {
            AlertUtil.showWarning("Validation [" + e.getCodeErreur() + "]", e.getMessage());
        }
    }

    @FXML
    private void onSupprimerClient() {
        Client selected = tableClients.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("Sélection requise", "Veuillez sélectionner un client à supprimer.");
            return;
        }
        try {
            clientService.supprimerClient(selected.getId());
            rafraichirTable();
            AlertUtil.showSuccess("Succès", "Client supprimé.");
        } catch (BusinessException e) {
            AlertUtil.showWarning("Suppression bloquée [" + e.getCodeErreur() + "]", e.getMessage());
        }
    }

    private void rafraichirTable() {
        if (tableClients != null) {
            tableClients.setItems(FXCollections.observableArrayList(clientService.listerTous()));
        }
    }

    @FXML private void goToHome()      { SceneManager.switchTo("home.fxml"); }
    @FXML private void goToVehicules() { SceneManager.switchTo("vehicule_view.fxml"); }
    @FXML private void goToLocations() { SceneManager.switchTo("location_view.fxml"); }
}
