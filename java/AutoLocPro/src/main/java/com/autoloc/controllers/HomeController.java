package com.autoloc.controllers;

import com.autoloc.dao.impl.ClientDaoImpl;
import com.autoloc.dao.impl.LocationDaoImpl;
import com.autoloc.dao.impl.VehiculeDaoImpl;
import com.autoloc.models.Location;
import com.autoloc.models.Vehicule;
import com.autoloc.services.ClientService;
import com.autoloc.services.LocationService;
import com.autoloc.services.VehiculeService;
import com.autoloc.services.impl.ClientServiceImpl;
import com.autoloc.services.impl.LocationServiceImpl;
import com.autoloc.services.impl.VehiculeServiceImpl;
import com.autoloc.utils.SceneManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.List;

/**
 * Étape 3.2 : Contrôleur du Tableau de Bord (`views/home.fxml`).
 * Aucun SQL ni règle métier : interroge exclusivement les Services.
 */
public class HomeController {

    private final VehiculeService vehiculeService =
            new VehiculeServiceImpl(new VehiculeDaoImpl(), new LocationDaoImpl());
    private final ClientService clientService =
            new ClientServiceImpl(new ClientDaoImpl(), new LocationDaoImpl());
    private final LocationService locationService =
            new LocationServiceImpl(new LocationDaoImpl(), new VehiculeDaoImpl(), new ClientDaoImpl());

    @FXML private Label lblTotalVehicules;
    @FXML private Label lblDisponibles;
    @FXML private Label lblLoues;
    @FXML private Label lblEnCours;
    @FXML private Label lblChiffreAffaires;

    @FXML private TableView<Vehicule> tableDispoApercu;
    @FXML private TableColumn<Vehicule, String> colDispoImmat;
    @FXML private TableColumn<Vehicule, String> colDispoModele;
    @FXML private TableColumn<Vehicule, String> colDispoPrix;

    @FXML private TableView<Location> tableEnCoursApercu;
    @FXML private TableColumn<Location, String> colLocId;
    @FXML private TableColumn<Location, String> colLocClient;
    @FXML private TableColumn<Location, String> colLocVehicule;
    @FXML private TableColumn<Location, String> colLocTotal;

    @FXML
    public void initialize() {
        colDispoImmat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getImmatriculation()));
        colDispoModele.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getMarque() + " " + d.getValue().getModele()));
        colDispoPrix.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPrixParJour() + " DH"));

        colLocId.setCellValueFactory(d -> new SimpleStringProperty("#" + d.getValue().getId()));
        colLocClient.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getClient().getNomComplet()));
        colLocVehicule.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getVehicule().getMarque() + " " + d.getValue().getVehicule().getModele()));
        colLocTotal.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMontantTotal() + " DH"));

        chargerIndicateurs();
    }

    private void chargerIndicateurs() {
        List<Vehicule> tous = vehiculeService.listerTous();
        List<Vehicule> dispos = vehiculeService.listerDisponibles();
        List<Location> enCours = locationService.listerEnCours();

        int nbTotal = tous.size();
        int nbDispo = dispos.size();
        int nbLoues = nbTotal - nbDispo;

        lblTotalVehicules.setText(String.valueOf(nbTotal));
        lblDisponibles.setText(String.valueOf(nbDispo));
        lblLoues.setText(String.valueOf(nbLoues));
        lblEnCours.setText(String.valueOf(enCours.size()));
        lblChiffreAffaires.setText(locationService.calculerChiffreAffairesTotal() + " DH");

        tableDispoApercu.setItems(FXCollections.observableArrayList(dispos));
        tableEnCoursApercu.setItems(FXCollections.observableArrayList(enCours));
    }

    @FXML private void goToHome()      { SceneManager.switchTo("home.fxml"); }
    @FXML private void goToVehicules() { SceneManager.switchTo("vehicule_view.fxml"); }
    @FXML private void goToClients()   { SceneManager.switchTo("client_view.fxml"); }
    @FXML private void goToLocations() { SceneManager.switchTo("location_view.fxml"); }
}
