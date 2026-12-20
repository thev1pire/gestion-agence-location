package com.autoloc;

/**
 * Lanceur principal pour IntelliJ IDEA (évite l'erreur "JavaFX runtime components are missing"
 * lors d'un lancement direct par clic sur Run sans options VM --module-path).
 */
public class Launcher {

    public static void main(String[] args) {
        Main.main(args);
    }
}
