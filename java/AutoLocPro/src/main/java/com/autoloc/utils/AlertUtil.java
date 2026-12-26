package com.autoloc.utils;

import com.autoloc.exceptions.BusinessException;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class AlertUtil {

    public static void avertir(String message) {
        new Alert(Alert.AlertType.WARNING, message).showAndWait();
    }

    public static boolean confirmer(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    public static void erreur(RuntimeException e) {
        if (e instanceof BusinessException erreur) {
            avertir(erreur.getCodeErreur() + " : " + erreur.getMessage());
        } else {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Opération impossible. Vérifiez la connexion "
                    + "et les tables de la base de données.").showAndWait();
        }
    }
}

