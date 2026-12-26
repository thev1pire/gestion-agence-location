package com.autoloc.controllers;

import com.autoloc.Main;
import com.autoloc.models.StatutVehicule;
import com.autoloc.models.Vehicule;
import com.autoloc.utils.AlertUtil;
import com.autoloc.utils.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class VehiculeController {
    @FXML private TextField recherche, immat, marque, modele, annee, prix;
    @FXML private ComboBox<String> filtre, categorie, carburant;
    @FXML private CheckBox disponibles;
    @FXML private Button supprimer, louer, valider;
    @FXML private Label titre;
    @FXML private TableView<Vehicule> table;
    @FXML private TableColumn<Vehicule, String> colImmat, colMarque, colModele, colCategorie, colCarburant;
    @FXML private TableColumn<Vehicule, Integer> colAnnee;
    @FXML private TableColumn<Vehicule, BigDecimal> colPrix;
    @FXML private TableColumn<Vehicule, StatutVehicule> colStatut;
    private List<Vehicule> parc = new ArrayList<>();
    private SceneManager sceneManager;

    public void setSceneManager(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    @FXML
    private void initialize() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        colImmat.setCellValueFactory(new PropertyValueFactory<>("immatriculation"));
        colMarque.setCellValueFactory(new PropertyValueFactory<>("marque"));
        colModele.setCellValueFactory(new PropertyValueFactory<>("modele"));
        colAnnee.setCellValueFactory(new PropertyValueFactory<>("annee"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colCarburant.setCellValueFactory(new PropertyValueFactory<>("carburant"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prixParJour"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(StatutVehicule statut, boolean vide) {
                super.updateItem(statut, vide);
                if (vide || statut == null) {
                    setGraphic(null);
                } else {
                    boolean libre = statut == StatutVehicule.DISPONIBLE;
                    Label badge = new Label(libre ? "Disponible" : "Loué");
                    badge.getStyleClass().add(libre ? "libre" : "loue");
                    setGraphic(badge);
                }
            }
        });

        categorie.getItems().addAll("Berline", "Citadine", "SUV", "Utilitaire", "Monospace");
        carburant.getItems().addAll("Diesel", "Essence", "Hybride", "Électrique");
        filtre.getItems().add("Toutes les catégories");
        filtre.getItems().addAll(categorie.getItems());
        filtre.getSelectionModel().selectFirst();
        recherche.textProperty().addListener((obs, ancien, texte) -> filtrer());
        table.getSelectionModel().selectedItemProperty().addListener((obs, ancien, v) -> remplir(v));
        charger();
    }

    private void charger() {
        try {
            parc = Main.vehiculeService.listerTous();
            filtrer();
        } catch (RuntimeException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void filtrer() {
        String mot = recherche.getText().trim().toLowerCase();
        table.getSelectionModel().clearSelection();
        table.getItems().clear();
        for (Vehicule v : parc) {
            String texte = v.getImmatriculation() + " " + v.getMarque() + " " + v.getModele();
            boolean bonneCategorie = filtre.getSelectionModel().getSelectedIndex() == 0
                    || v.getCategorie().equals(filtre.getValue());
            boolean libre = v.getStatut() == StatutVehicule.DISPONIBLE;
            if (texte.toLowerCase().contains(mot) && bonneCategorie && (!disponibles.isSelected() || libre)) {
                table.getItems().add(v);
            }
        }
    }

    private void remplir(Vehicule v) {
        titre.setText(v == null ? "Nouveau véhicule" : "Fiche véhicule");
        valider.setText(v == null ? "Ajouter" : "Modifier");
        supprimer.setDisable(v == null);
        louer.setDisable(v == null || v.getStatut() != StatutVehicule.DISPONIBLE);
        immat.setText(v == null ? "" : v.getImmatriculation());
        marque.setText(v == null ? "" : v.getMarque());
        modele.setText(v == null ? "" : v.getModele());
        annee.setText(v == null ? "" : String.valueOf(v.getAnnee()));
        prix.setText(v == null ? "" : v.getPrixParJour().toPlainString());
        categorie.setValue(v == null ? null : v.getCategorie());
        carburant.setValue(v == null ? null : v.getCarburant());
    }

    @FXML
    private void nouveau() {
        table.getSelectionModel().clearSelection();
        remplir(null);
        immat.requestFocus();
    }

    @FXML
    private void enregistrer() {
        if (categorie.getValue() == null || carburant.getValue() == null) {
            AlertUtil.avertir("Choisissez la catégorie et le carburant.");
            return;
        }
        Vehicule selection = table.getSelectionModel().getSelectedItem();
        Vehicule v = new Vehicule();
        try {
            v.setImmatriculation(immat.getText());
            v.setMarque(marque.getText());
            v.setModele(modele.getText());
            v.setAnnee(Integer.parseInt(annee.getText().trim()));
            v.setCategorie(categorie.getValue());
            v.setCarburant(carburant.getValue());
            v.setPrixParJour(new BigDecimal(prix.getText().trim().replace(',', '.')));
            if (selection == null) {
                Main.vehiculeService.ajouterVehicule(v);
            } else {
                v.setId(selection.getId());
                v.setStatut(selection.getStatut());
                Main.vehiculeService.modifierVehicule(v);
            }
            nouveau();
            recherche.clear();
            filtre.getSelectionModel().selectFirst();
            charger();
        } catch (NumberFormatException e) {
            AlertUtil.avertir("Vérifiez l’année et le prix par jour.");
        } catch (RuntimeException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void supprimer() {
        Vehicule v = table.getSelectionModel().getSelectedItem();
        if (v != null && AlertUtil.confirmer("Supprimer le véhicule " + v.getImmatriculation() + " ?")) {
            try {
                Main.vehiculeService.supprimerVehicule(v.getId());
                charger();
            } catch (RuntimeException e) {
                AlertUtil.erreur(e);
            }
        }
    }

    @FXML
    private void louer() {
        sceneManager.louer(table.getSelectionModel().getSelectedItem());
    }
}

