package com.mycompany.conservatorylibrary.model;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class VoceModifica {

    private static final DateTimeFormatter OROLOGIO = DateTimeFormatter.ofPattern("dd/MM/yyyy, HH:mm");
    private final long id;
    private final Instant quando;
    private final long utenteId;
    private final String autore;
    private final TipoModifica azione;
    private final String oggetto;
    private final String testo;

    public VoceModifica(long id, Instant quando, long utenteId, String autore,
                        TipoModifica azione, String oggetto, String testo) {
        this.id = id;
        this.quando = quando;
        this.utenteId = utenteId;
        this.autore = autore;
        this.azione = azione;
        this.oggetto = oggetto;
        this.testo = testo;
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

    public TipoModifica getAzione() {
        return azione;
    }

    public String getOggetto() {
        return oggetto;
    }

    public String getTesto() {
        return testo;
    }

    /** true quando l'account che l'ha scritta non c'e' piu'. */
    public boolean isOrfana() {
        return utenteId == 0;
    }
}
