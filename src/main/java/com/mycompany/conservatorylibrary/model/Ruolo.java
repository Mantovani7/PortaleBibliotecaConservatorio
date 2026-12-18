package com.mycompany.conservatorylibrary.model;

public enum Ruolo {

    AUTORE("Autore"),
    CURATORE("Curatore"),
    RELATORE("Relatore"),
    TESISTA("Tesista");

    private final String etichetta;

    Ruolo(String etichetta) {
        this.etichetta = etichetta;
    }

    public String getEtichetta() {
        return etichetta;
    }

    public static Ruolo da(String testo) {
        if (testo == null || testo.isBlank()) {
            return null;
        }
        String pulito = testo.trim();
        for (Ruolo r : values()) {
            if (r.etichetta.equalsIgnoreCase(pulito) || r.name().equalsIgnoreCase(pulito)) {
                return r;
            }
        }
        return null;
    }
}
