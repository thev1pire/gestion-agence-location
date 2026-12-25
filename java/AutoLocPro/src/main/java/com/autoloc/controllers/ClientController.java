package com.autoloc.controllers;

import com.autoloc.dao.impl.ClientDaoImpl;
import com.autoloc.dao.impl.LocationDaoImpl;
import com.autoloc.exceptions.BusinessException;
import com.autoloc.models.Client;
import com.autoloc.services.ClientService;
import com.autoloc.services.impl.ClientServiceImpl;
import com.autoloc.utils.AlertUtil;
import com.autoloc.utils.SceneManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;

/**
 * Étape 3.2 : Contrôleur de l'Écran 2 — Gestion des Clients (`views/client_view.fxml`).
 */
public class ClientController {

    private final ClientService clientService =
            new ClientServiceImpl(new ClientDaoImpl(), new LocationDaoImpl());

    @FXML private TextField txtRecherche;
    @FXML private Label lblCountClients;

    @FXML private TableView<Client> tableClients;
    @FXML private TableColumn<Client, String> colId;
    @FXML private TableColumn<Client, String> colCin;
    @FXML private TableColumn<Client, String> colNomComplet;
    @FXML private TableColumn<Client, String> colTelephone;
    @FXML private TableColumn<Client, String> colPermis;
    @FXML private TableColumn<Client, String> colEmail;

    @FXML private Label lblFormClientTitle;
    @FXML private TextField txtCin;
    @FXML private TextField txtNom;
    @FXML private TextField txtPrenom;
    @FXML private TextField txtTelephone;
    @FXML private TextField txtEmail;
    @FXML private TextField txtPermis;

    private Client selectedClient;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        colCin.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCin()));
        colNomComplet.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNomComplet()));
        colTelephone.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTelephone()));
        colPermis.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNumeroPermis()));
        colEmail.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getEmail() != null ? d.getValue().getEmail() : "—"));

        tableClients.getSelectionModel().selectedItemProperty().addListener((obs, oldC, newC) -> {
            if (newC != null) {
                remplirFormulaire(newC);
            }
        });

        rafraichirTable();
    }

    @FXML
    private void onRechercher() {
        rafraichirTable();
    }

    @FXML
    private void onEnregistrer() {
        try {
            if (selectedClient == null) {
                Client nouveau = new Client(
                        txtCin.getText(),
                        txtNom.getText(),
                        txtPrenom.getText(),
                        txtTelephone.getText(),
                        txtEmail.getText(),
                        txtPermis.getText()
                );
                clientService.ajouterClient(nouveau);
                AlertUtil.showSuccess("Client ajouté", "La fiche client a été enregistrée avec succès.");
            } else {
                selectedClient.setCin(txtCin.getText());
                selectedClient.setNom(txtNom.getText());
                selectedClient.setPrenom(txtPrenom.getText());
                selectedClient.setTelephone(txtTelephone.getText());
                selectedClient.setEmail(txtEmail.getText());
                selectedClient.setNumeroPermis(txtPermis.getText());
                clientService.modifierClient(selectedClient);
                AlertUtil.showSuccess("Client mis à jour", "Les coordonnées du client ont été enregistrées.");
            }
            onReinitialiser();
            rafraichirTable();
        } catch (BusinessException e) {
            AlertUtil.showWarning("Règle métier [" + e.getCodeErreur() + "]", e.getMessage());
        }
    }

    @FXML
    private void onSupprimer() {
        Client cible = tableClients.getSelectionModel().getSelectedItem();
        if (cible == null) {
            AlertUtil.showWarning("Aucune sélection", "Veuillez sélectionner un client dans le tableau.");
            return;
        }
        try {
            clientService.supprimerClient(cible.getId());
            onReinitialiser();
            rafraichirTable();
            AlertUtil.showSuccess("Client supprimé", "La fiche client a été supprimée.");
        } catch (BusinessException e) {
            AlertUtil.showWarning("Suppression refusée [" + e.getCodeErreur() + "]", e.getMessage());
        }
    }

    @FXML
    private void onReinitialiser() {
        selectedClient = null;
        tableClients.getSelectionModel().clearSelection();
        lblFormClientTitle.setText("Ajouter un Client");
        txtCin.clear();
        txtNom.clear();
        txtPrenom.clear();
        txtTelephone.clear();
        txtEmail.clear();
        txtPermis.clear();
    }

    private void remplirFormulaire(Client c) {
        selectedClient = c;
        lblFormClientTitle.setText("Modifier Client #" + c.getId());
        txtCin.setText(c.getCin());
        txtNom.setText(c.getNom());
        txtPrenom.setText(c.getPrenom());
        txtTelephone.setText(c.getTelephone());
        txtEmail.setText(c.getEmail() != null ? c.getEmail() : "");
        txtPermis.setText(c.getNumeroPermis());
    }

    private void rafraichirTable() {
        String q = txtRecherche.getText() != null ? txtRecherche.getText().trim() : "";
        List<Client> list = clientService.rechercher(q);
        tableClients.setItems(FXCollections.observableArrayList(list));
        lblCountClients.setText(list.size() + " client(s) enregistré(s)");
    }

    @FXML private void goToHome()      { SceneManager.switchTo("home.fxml"); }
    @FXML private void goToVehicules() { SceneManager.switchTo("vehicule_view.fxml"); }
    @FXML private void goToClients()   { SceneManager.switchTo("client_view.fxml"); }
    @FXML private void goToLocations() { SceneManager.switchTo("location_view.fxml"); }
}
