package com.mycompany.conservatorylibrary.model;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class VoceAccesso {

    private static final DateTimeFormatter OROLOGIO = DateTimeFormatter.ofPattern("dd/MM/yyyy, HH:mm");
    private final long id;
    private final Instant quando;
    private final long utenteId;
    private final String autore;

    private final TipoAccesso tipo;

    public VoceAccesso(long id, Instant quando, long utenteId, String autore, TipoAccesso tipo) {
        this.id = id;
        this.quando = quando;
        this.utenteId = utenteId;
        this.autore = autore;
        this.tipo = tipo;
    }

    public long getId() {
        return id;
    }

    public Instant getQuando() {
        return quando;
    }

    public String getMomento() {
        return quando == null ? "" : OROLOGIO.format(quando.atZone(ZoneId.systemDefault()));
    }

    public long getUtenteId() {
        return utenteId;
    }

    public String getAutore() {
        return autore;
    }

    public TipoAccesso getTipo() {
        return tipo;
    }

    public boolean isSenzaNome() {
        return utenteId > 0 && autore == null;
    }

    public boolean isSenzaAccount() {
        return utenteId == 0;
    }
}
