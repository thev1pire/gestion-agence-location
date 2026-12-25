package com.autoloc.utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Étape 3.3 : Gestionnaire centralisé de navigation multi-scènes (FXML).
 */
public final class SceneManager {

    private static Stage primaryStage;

    private SceneManager() {
    }

    public static void init(Stage stage) {
        primaryStage = stage;
    }

    public static void switchTo(String fxmlFileName) {
        if (primaryStage == null) {
            throw new IllegalStateException("SceneManager non initialisé.");
        }
        try {
            URL fxmlUrl = SceneManager.class.getResource("/views/" + fxmlFileName);
            if (fxmlUrl == null) {
                throw new IllegalArgumentException("Fichier FXML introuvable : /views/" + fxmlFileName);
            }
            Parent root = FXMLLoader.load(fxmlUrl);
            double width = primaryStage.getScene() != null ? primaryStage.getScene().getWidth() : 1240;
            double height = primaryStage.getScene() != null ? primaryStage.getScene().getHeight() : 760;

            Scene scene = new Scene(root, width, height);
            URL cssUrl = SceneManager.class.getResource("/css/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            primaryStage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.showError("Erreur de chargement FXML",
                    "Impossible d'ouvrir la vue " + fxmlFileName + " : " + e.getMessage());
        }
    }
}
