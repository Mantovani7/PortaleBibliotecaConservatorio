package com.mycompany.conservatorylibrary.persistent.dao;

import com.mycompany.conservatorylibrary.model.TipoModifica;
import com.mycompany.conservatorylibrary.model.VoceAccesso;
import com.mycompany.conservatorylibrary.model.VoceModifica;
import java.time.Instant;
import java.util.ArrayList;

// I due registri: i log e chi ha modificsato qualcosa
public interface LogDAO {

    // Accesso riuscito: credenziali valide e sessione aperta
    void accesso(long utenteId);
    // Logout
    void uscita(long utenteId);

    // La sessione è finita da sola: ora di inattivita' scaduta
    void scadenza(long utenteId, Instant quando);

    // Credenziali rifiutate
    void fallito();

    // Qualcuno ha chiesto una pagina riservata senza averne diritto
    void negato(long utenteId);

    // =====================================================================
    //  IL REGISTRO DELLE MODIFICHE
    // =====================================================================

    // Segna una scrittura fatta nell'area riservata
    void modifica(long utenteId, TipoModifica azione, String oggetto, String testo);

    // Le righe del registro delle modifiche
    ArrayList<VoceModifica> modifiche(String ordine, boolean crescente, int quante);

    // Quante righe ha in tutto il registro delle modifiche
    long quanteModifiche();

    // Le righe del registro degli accessi
    ArrayList<VoceAccesso> accessi(String ordine, boolean crescente, int quante);

    // Quante righe ha il registro degli accessi in tutto
    long quantiAccessi();
}
