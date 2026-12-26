package com.autoloc;

import com.autoloc.dao.impl.ClientDaoImpl;
import com.autoloc.dao.impl.LocationDaoImpl;
import com.autoloc.dao.impl.VehiculeDaoImpl;
import com.autoloc.services.ClientService;
import com.autoloc.services.LocationService;
import com.autoloc.services.VehiculeService;
import com.autoloc.services.impl.ClientServiceImpl;
import com.autoloc.services.impl.LocationServiceImpl;
import com.autoloc.services.impl.VehiculeServiceImpl;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;

public class Main extends Application {

    private static final ClientDaoImpl clients = new ClientDaoImpl();
    private static final VehiculeDaoImpl vehicules = new VehiculeDaoImpl();
    private static final LocationDaoImpl locations = new LocationDaoImpl();

    public static final ClientService clientService = new ClientServiceImpl(clients, locations);
    public static final VehiculeService vehiculeService = new VehiculeServiceImpl(vehicules, locations);
    public static final LocationService locationService = new LocationServiceImpl(locations, vehicules, clients);

    @Override
    public void start(Stage stage) throws IOException {
        Locale.setDefault(Locale.FRANCE);
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/main.fxml"));
        Scene scene = new Scene(loader.load(), 1180, 740);
        scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        stage.setTitle("AutoLoc Pro");
        stage.setMinWidth(1000);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
