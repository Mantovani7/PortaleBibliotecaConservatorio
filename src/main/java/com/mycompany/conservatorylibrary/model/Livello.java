package com.mycompany.conservatorylibrary.model;

public enum Livello {

    BASE(1, "Base"),
    INTERMEDIO(2, "Intermedio"),
    AVANZATO(3, "Avanzato"),
    RICERCA(4, "Ricerca");

    private final int codice;
    private final String etichetta;

    Livello(int codice, String etichetta) {
        this.codice = codice;
        this.etichetta = etichetta;
    }

    public int getCodice() {
        return codice;
    }

    public String getEtichetta() {
        return etichetta;
    }

    public static Livello da(Integer codice) {
        if (codice == null) {
            return null;
        }
        for (Livello l : values()) {
            if (l.codice == codice) {
                return l;
            }
        }
        return null;
    }

    public static Livello da(String testo) {

        if (testo == null || testo.isBlank()) {
            return null;
        }
        String pulito = testo.trim();

        if (pulito.matches("\\d{1,3}")) {
            return da(Integer.valueOf(pulito));
        }
        for (Livello l : values()) {
            if (l.etichetta.equalsIgnoreCase(pulito) || l.name().equalsIgnoreCase(pulito)) {
                return l;
            }
        }
        return null;
    }

    public static String etichettaDi(Livello livello) {
        return livello == null ? "" : livello.etichetta;
    }
}
