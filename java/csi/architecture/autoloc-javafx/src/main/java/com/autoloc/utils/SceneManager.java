package com.autoloc.utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Étape 3.3 : Gestionnaire centralisé des scènes FXML (multi-écrans).
 * Charge les fichiers depuis `src/main/resources/views/` et applique `css/styles.css`.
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
            throw new IllegalStateException("SceneManager n'est pas initialisé. Appelez SceneManager.init(stage).");
        }
        try {
            URL fxmlUrl = SceneManager.class.getResource("/views/" + fxmlFileName);
            if (fxmlUrl == null) {
                throw new IllegalArgumentException("Vue FXML introuvable : /views/" + fxmlFileName);
            }
            Parent root = FXMLLoader.load(fxmlUrl);
            Scene scene = new Scene(root, 1200, 760);

            URL cssUrl = SceneManager.class.getResource("/css/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            primaryStage.setScene(scene);
        } catch (IOException e) {
            AlertUtil.showError("Erreur de navigation", "Impossible de charger l'écran : " + fxmlFileName);
        }
    }
}
