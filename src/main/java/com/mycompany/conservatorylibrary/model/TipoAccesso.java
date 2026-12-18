package com.mycompany.conservatorylibrary.model;

public enum TipoAccesso {

    ACCESSO(0),
    USCITA(1),
    FALLITO(2),
    SCADENZA(3),
    NEGATO(4);

    private final int code;
    private final String etichetta;

    TipoAccesso(int code) {
        this.code = code;
        this.etichetta = switch (code) {
            case 0 -> "Entrato";
            case 1 -> "Uscito";
            case 2 -> "Tentativo fallito";
            case 3 -> "Sessione scaduta";
            default -> "Accesso negato";
        };
    }

    public int getCode() {
        return code;
    }

    public String getEtichetta() {
        return etichetta;
    }
    
    public static TipoAccesso da(int codice) {
        for (TipoAccesso t : values()) {
            if (t.code == codice) {
                return t;
            }
        }
        return null;
    }
}
