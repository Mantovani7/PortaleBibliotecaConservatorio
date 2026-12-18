package com.mycompany.conservatorylibrary.web.util;

import com.mycompany.conservatorylibrary.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

// La sessione dell'utente collegato
public final class Sessione {

    private Sessione() {
    }

    // Utente collegato
    public static User utente(HttpServletRequest request) {
        HttpSession sessione = request.getSession(false);
        if (sessione == null) {
            return null;
        }
        Object attributo = sessione.getAttribute(Attributi.UTENTE);
        return (attributo instanceof User) ? (User) attributo : null;
    }

    // Apre la sessione dell'utente appena autenticato
    public static void apri(HttpServletRequest request, User utente) {
        HttpSession vecchia = request.getSession(false);
        if (vecchia != null) {
            vecchia.invalidate();
        }
        request.getSession(true).setAttribute(Attributi.UTENTE, utente);
    }

    public static void parcheggia(HttpServletRequest request, String chiave, Object valore) {
        request.getSession(true).setAttribute(chiave, valore);
    }

    // Sposta dalla sessione alla richiesta i valori sotto queste chiavi
    public static void consuma(HttpServletRequest request, String... chiavi) {
        HttpSession sessione = request.getSession(false);
        if (sessione == null) {
            return;
        }
        for (String chiave : chiavi) {
            Object valore = sessione.getAttribute(chiave);
            if (valore != null) {
                request.setAttribute(chiave, valore);
                sessione.removeAttribute(chiave);
            }
        }
    }

    public static void avviso(HttpServletRequest request, String messaggio, boolean riuscito) {
        parcheggia(request, Attributi.AVVISO, messaggio);
        parcheggia(request, Attributi.AVVISO_OK, riuscito);
    }

    /** Sposta l'avviso dalla sessione alla richiesta e lo CONSUMA. */
    public static void consumaAvviso(HttpServletRequest request) {
        consuma(request, Attributi.AVVISO, Attributi.AVVISO_OK);
    }

    // Chiude la sessione
    public static void chiudi(HttpServletRequest request) {
        HttpSession sessione = request.getSession(false);
        if (sessione != null) {
            sessione.setAttribute(Attributi.USCITA_VOLONTARIA, Boolean.TRUE);
            sessione.invalidate();
        }
    }
}
