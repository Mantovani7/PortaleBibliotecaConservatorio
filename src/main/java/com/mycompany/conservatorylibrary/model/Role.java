package com.mycompany.conservatorylibrary.model;

public enum Role {

    LIBRARIAN(0, "Bibliotecario"),
    ADMIN(1, "Amministratore");

    private final int code;
    private final String etichetta;

    Role(int code, String etichetta) {
        this.code = code;
        this.etichetta = etichetta;
    }

    public int getCode() {
        return code;
    }

    public String getEtichetta() {
        return etichetta;
    }
}
