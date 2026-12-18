package com.mycompany.conservatorylibrary.model;

public enum Ebp {

    DIVULGAZIONE(1, "Divulgazione"),
    TEORIA(2, "Teoria e speculazione"),
    EMPIRICO(3, "Studio empirico / Ricerca clinica");

    private final int codice;
    private final String etichetta;

    Ebp(int codice, String etichetta) {
        this.codice = codice;
        this.etichetta = etichetta;
    }

    public int getCodice() {
        return codice;
    }

    public String getEtichetta() {
        return etichetta;
    }

    public static Ebp da(Integer codice) {
        if (codice == null) {
            return null;
        }
        for (Ebp e : values()) {
            if (e.codice == codice) {
                return e;
            }
        }
        return null;
    }

    public static Ebp da(String testo) {

        if (testo == null || testo.isBlank()) {
            return null;
        }
        String pulito = testo.trim();

        if (pulito.matches("\\d{1,3}")) {
            return da(Integer.valueOf(pulito));
        }
        for (Ebp e : values()) {
            if (e.etichetta.equalsIgnoreCase(pulito) || e.name().equalsIgnoreCase(pulito)) {
                return e;
            }
        }
        
        return da(pulito.substring(0, 1).matches("\\d") ? Integer.valueOf(pulito.substring(0, 1)) : null);
    }

    public static String etichettaDi(Ebp ebp) {
        return ebp == null ? "" : ebp.etichetta;
    }
}
