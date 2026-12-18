package com.mycompany.conservatorylibrary.model;

// Una copia fisica del documento e dove sta sullo scaffale.

public final class Copia {

    private final long id;
    private final String collocazione;
    private final boolean disponibile;

    public Copia(long id, String collocazione, boolean disponibile) {
        this.id = id;
        this.collocazione = collocazione;
        this.disponibile = disponibile;
    }

    public Copia(long id, String collocazione) {
        this(id, collocazione, true);
    }

    public long getId() {
        return id;
    }

    public String getCollocazione() {
        return collocazione;
    }

    public boolean isDisponibile() {
        return disponibile;
    }

    public boolean isSenzaPosto() {
        return collocazione == null || collocazione.isBlank();
    }
}
