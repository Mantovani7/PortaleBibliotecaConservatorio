package com.mycompany.conservatorylibrary.model;

public enum TipoModifica {

    INSERIMENTO("Inserimento"),
    MODIFICA("Modifica"),
    ELIMINAZIONE("Eliminazione");

    private final String etichetta;

    TipoModifica(String etichetta) {
        this.etichetta = etichetta;
    }

    public String getEtichetta() {
        return etichetta;
    }

    public static TipoModifica da(String testo) {
        if (testo == null || testo.isBlank()) {
            return null;
        }
        String pulito = testo.trim();
        for (TipoModifica t : values()) {
            if (t.etichetta.equalsIgnoreCase(pulito) || t.name().equalsIgnoreCase(pulito)) {
                return t;
            }
        }
        return null;
    }
}
