package com.autoloc;

import com.autoloc.utils.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Étape 3 : Point d'entrée de l'application Desktop JavaFX.
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        SceneManager.init(primaryStage);
        primaryStage.setTitle("AutoLoc Pro — Gestion de Location de Voitures (Agence Locale)");
        primaryStage.setMinWidth(1024);
        primaryStage.setMinHeight(680);
        SceneManager.switchTo("home.fxml");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
