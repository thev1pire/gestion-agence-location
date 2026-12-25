package com.autoloc.controllers;

import com.autoloc.dao.impl.LocationDaoImpl;
import com.autoloc.dao.impl.VehiculeDaoImpl;
import com.autoloc.exceptions.BusinessException;
import com.autoloc.models.StatutVehicule;
import com.autoloc.models.Vehicule;
import com.autoloc.services.VehiculeService;
import com.autoloc.services.impl.VehiculeServiceImpl;
import com.autoloc.utils.AlertUtil;
import com.autoloc.utils.SceneManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Étape 3.2 : Contrôleur de l'Écran 1 — Catalogue des Véhicules (`views/vehicule_view.fxml`).
 */
public class VehiculeController {

    private final VehiculeService vehiculeService =
            new VehiculeServiceImpl(new VehiculeDaoImpl(), new LocationDaoImpl());

    @FXML private TextField txtRecherche;
    @FXML private ComboBox<String> cmbFiltreCategorie;
    @FXML private CheckBox chkDisponiblesUniquement;
    @FXML private Label lblCountInfo;

    @FXML private TableView<Vehicule> tableVehicules;
    @FXML private TableColumn<Vehicule, String> colId;
    @FXML private TableColumn<Vehicule, String> colImmat;
    @FXML private TableColumn<Vehicule, String> colModele;
    @FXML private TableColumn<Vehicule, String> colCategorie;
    @FXML private TableColumn<Vehicule, String> colCarburant;
    @FXML private TableColumn<Vehicule, String> colPrix;
    @FXML private TableColumn<Vehicule, String> colStatut;

    @FXML private Label lblFormTitle;
    @FXML private TextField txtImmatriculation;
    @FXML private TextField txtMarque;
    @FXML private TextField txtModele;
    @FXML private TextField txtAnnee;
    @FXML private ComboBox<String> cmbCategorie;
    @FXML private ComboBox<String> cmbCarburant;
    @FXML private TextField txtPrixParJour;

    private Vehicule selectedVehicule;

    @FXML
    public void initialize() {
        cmbFiltreCategorie.setItems(FXCollections.observableArrayList(
                "Toutes catégories", "Citadine", "Berline", "SUV", "Utilitaire"));
        cmbFiltreCategorie.getSelectionModel().selectFirst();

        cmbCategorie.setItems(FXCollections.observableArrayList("Citadine", "Berline", "SUV", "Utilitaire"));
        cmbCategorie.getSelectionModel().select("Berline");

        cmbCarburant.setItems(FXCollections.observableArrayList("Diesel", "Essence", "Hybride", "Électrique"));
        cmbCarburant.getSelectionModel().selectFirst();
        txtAnnee.setText("2025");

        colId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        colImmat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getImmatriculation()));
        colModele.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getMarque() + " " + d.getValue().getModele() + " (" + d.getValue().getAnnee() + ")"));
        colCategorie.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCategorie()));
        colCarburant.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCarburant()));
        colPrix.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPrixParJour() + " DH"));
        colStatut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatut().name()));

        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label pill = new Label("DISPONIBLE".equals(item) ? "● DISPONIBLE" : "● LOUÉ");
                    pill.getStyleClass().add("DISPONIBLE".equals(item) ? "badge-disponible" : "badge-loue");
                    setGraphic(pill);
                    setText(null);
                }
            }
        });

        tableVehicules.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                remplirFormulaire(newV);
            }
        });

        rafraichirTable();
    }

    @FXML
    private void onFiltrer() {
        rafraichirTable();
    }

    @FXML
    private void onEnregistrer() {
        try {
            int annee = Integer.parseInt(txtAnnee.getText().trim());
            BigDecimal prix = new BigDecimal(txtPrixParJour.getText().trim().replace(",", "."));

            if (selectedVehicule == null) {
                Vehicule nouveau = new Vehicule(
                        txtImmatriculation.getText(),
                        txtMarque.getText(),
                        txtModele.getText(),
                        annee,
                        cmbCategorie.getValue(),
                        cmbCarburant.getValue(),
                        prix
                );
                vehiculeService.ajouterVehicule(nouveau);
                AlertUtil.showSuccess("Véhicule ajouté", "Le véhicule a été ajouté au parc (Statut : DISPONIBLE).");
            } else {
                selectedVehicule.setImmatriculation(txtImmatriculation.getText());
                selectedVehicule.setMarque(txtMarque.getText());
                selectedVehicule.setModele(txtModele.getText());
                selectedVehicule.setAnnee(annee);
                selectedVehicule.setCategorie(cmbCategorie.getValue());
                selectedVehicule.setCarburant(cmbCarburant.getValue());
                selectedVehicule.setPrixParJour(prix);
                vehiculeService.modifierVehicule(selectedVehicule);
                AlertUtil.showSuccess("Véhicule mis à jour", "Les modifications ont été enregistrées.");
            }
            onReinitialiser();
            rafraichirTable();
        } catch (NumberFormatException e) {
            AlertUtil.showWarning("Format numérique invalide", "Veuillez saisir une année et un prix journalier numériques valides.");
        } catch (BusinessException e) {
            AlertUtil.showWarning("Règle métier [" + e.getCodeErreur() + "]", e.getMessage());
        }
    }

    @FXML
    private void onSupprimer() {
        Vehicule cible = tableVehicules.getSelectionModel().getSelectedItem();
        if (cible == null) {
            AlertUtil.showWarning("Aucune sélection", "Veuillez sélectionner un véhicule dans le tableau.");
            return;
        }
        try {
            vehiculeService.supprimerVehicule(cible.getId());
            onReinitialiser();
            rafraichirTable();
            AlertUtil.showSuccess("Suppression réussie", "Le véhicule a été supprimé du catalogue.");
        } catch (BusinessException e) {
            AlertUtil.showWarning("Suppression refusée [" + e.getCodeErreur() + "]", e.getMessage());
        }
    }

    @FXML
    private void onReinitialiser() {
        selectedVehicule = null;
        tableVehicules.getSelectionModel().clearSelection();
        lblFormTitle.setText("Ajouter un Véhicule");
        txtImmatriculation.clear();
        txtMarque.clear();
        txtModele.clear();
        txtAnnee.setText("2025");
        txtPrixParJour.clear();
        cmbCategorie.getSelectionModel().select("Berline");
        cmbCarburant.getSelectionModel().selectFirst();
    }

    private void remplirFormulaire(Vehicule v) {
        selectedVehicule = v;
        lblFormTitle.setText("Modifier Véhicule #" + v.getId());
        txtImmatriculation.setText(v.getImmatriculation());
        txtMarque.setText(v.getMarque());
        txtModele.setText(v.getModele());
        txtAnnee.setText(String.valueOf(v.getAnnee()));
        cmbCategorie.setValue(v.getCategorie());
        cmbCarburant.setValue(v.getCarburant());
        txtPrixParJour.setText(v.getPrixParJour().toPlainString());
    }

    private void rafraichirTable() {
        List<Vehicule> base = chkDisponiblesUniquement.isSelected()
                ? vehiculeService.listerDisponibles()
                : vehiculeService.listerTous();

        String q = txtRecherche.getText() != null ? txtRecherche.getText().trim().toLowerCase() : "";
        String cat = cmbFiltreCategorie.getValue();

        List<Vehicule> filtres = base.stream()
                .filter(v -> cat == null || "Toutes catégories".equals(cat) || cat.equalsIgnoreCase(v.getCategorie()))
                .filter(v -> q.isEmpty() || (v.getImmatriculation() + " " + v.getMarque() + " " + v.getModele()).toLowerCase().contains(q))
                .collect(Collectors.toList());

        tableVehicules.setItems(FXCollections.observableArrayList(filtres));
        long nbDispo = filtres.stream().filter(v -> v.getStatut() == StatutVehicule.DISPONIBLE).count();
        lblCountInfo.setText(filtres.size() + " véhicule(s) affiché(s) — dont " + nbDispo + " disponible(s)");
    }

    @FXML private void goToHome()      { SceneManager.switchTo("home.fxml"); }
    @FXML private void goToVehicules() { SceneManager.switchTo("vehicule_view.fxml"); }
    @FXML private void goToClients()   { SceneManager.switchTo("client_view.fxml"); }
    @FXML private void goToLocations() { SceneManager.switchTo("location_view.fxml"); }
}
