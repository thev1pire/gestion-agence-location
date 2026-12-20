package com.autoloc.exceptions;

/**
 * Étape 2 : Exception métier levée par la couche Service dès qu'une règle de
 * gestion est violée (dates incohérentes, véhicule déjà loué, doublon, etc.).
 */
public class BusinessException extends RuntimeException {

    private final String codeErreur;

    public BusinessException(String message) {
        this("ERR-BUSINESS", message);
    }

    public BusinessException(String codeErreur, String message) {
        super(message);
        this.codeErreur = codeErreur;
    }

    public String getCodeErreur() {
        return codeErreur;
    }
}
