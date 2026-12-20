package com.autoloc;

import com.autoloc.utils.DatabaseInitializer;
import com.autoloc.utils.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Étape 3 : Classe Application JavaFX principale.
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        DatabaseInitializer.initIfNeeded();
        SceneManager.init(primaryStage);
        primaryStage.setTitle("AutoLoc Pro — Gestion de Location de Voitures (Agence Locale)");
        primaryStage.setMinWidth(1120);
        primaryStage.setMinHeight(720);
        SceneManager.switchTo("home.fxml");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
