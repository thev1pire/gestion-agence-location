package com.autoloc.exceptions;

/**
 * Étape 2 : Exception métier personnalisée signalant toute violation d'une règle de gestion.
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
