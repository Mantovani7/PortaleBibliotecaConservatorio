package com.mycompany.conservatorylibrary.search.admin;

import com.mycompany.conservatorylibrary.model.Contributore;
import com.mycompany.conservatorylibrary.model.Role;
import com.mycompany.conservatorylibrary.model.TipoModifica;
import com.mycompany.conservatorylibrary.model.User;
import com.mycompany.conservatorylibrary.persistent.dao.PersonaDAO;
import com.mycompany.conservatorylibrary.persistent.dao.UserDAO;
import com.mycompany.conservatorylibrary.web.AbstractAdminServlet;
import com.mycompany.conservatorylibrary.web.util.Attributi;
import com.mycompany.conservatorylibrary.web.util.Pages;
import com.mycompany.conservatorylibrary.web.util.Sessione;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;

//La creazione di un account
public class EditUtente extends AbstractAdminServlet {

    private static final String NUOVA = "nuova";

    @Override
    protected boolean soloAmministratore() {
        return true;
    }

    @Override
    protected void mostra(HttpServletRequest request, HttpServletResponse response, User utente) throws ServletException, IOException {

        Sessione.consumaAvviso(request);
        // La password fa tappa in sessione e viene fatta comparire
        Sessione.consuma(request, Attributi.PASSWORD_GENERATA, Attributi.UTENTE_CREATO);

        prepara(request);
        requestRedirect(request, response, Pages.UTENTE);
    }

    /** Le persone fra cui scegliere, e i due ruoli. */
    private void prepara(HttpServletRequest request) {
        request.setAttribute(Attributi.PERSONE, factoryDAO.getPersonaDAO().elenco());
        request.setAttribute(Attributi.RUOLI_UTENTE, Role.values());
    }

    // Creazione
    @Override
    protected void salva(HttpServletRequest request, HttpServletResponse response, User utente) throws ServletException, IOException {

        String scelta = request.getParameter(Attributi.PERSONA_ID);
        long personaId = NUOVA.equals(scelta) ? 0 : id(scelta);

        String nome = testo(request, Attributi.NOME);
        String cognome = testo(request, Attributi.COGNOME);
        String email = testo(request, Attributi.USERNAME);
        Role ruolo = ruolo(request.getParameter(Attributi.RUOLO_UTENTE));

        if (personaId == 0 && !NUOVA.equals(scelta)) {
            indietro(request, response, "Scegli una persona, o scrivine una nuova.");
            return;
        }
        if (personaId == 0 && (nome == null || cognome == null)) {
            indietro(request, response, "Di una persona nuova servono nome e cognome.");
            return;
        }
        if (email == null) {
            indietro(request, response, "Serve l’indirizzo di posta: è il nome utente.");
            return;
        }
        if (!indirizzoValido(email)) {
            indietro(request, response,
                    "«" + email + "» non sembra un indirizzo di posta.");
            return;
        }
        if (ruolo == null) {
            indietro(request, response, "Scegli il ruolo.");
            return;
        }

        if (personaId == 0 && !"si".equals(request.getParameter(Attributi.CONFERMA))) {
            ArrayList<Contributore> simili = factoryDAO.getPersonaDAO().simili(nome, cognome);
            if (!simili.isEmpty()) {
                request.setAttribute(Attributi.SIMILI, simili);
                indietro(request, response, null);
                return;
            }
        }


        UserDAO.Esito esito = factoryDAO.getUserDAO()
                .creaUtente(personaId, nome, cognome, email, ruolo);

        if (!esito.riuscito()) {
            indietro(request, response, spiegazione(esito.getStato(), email));
            return;
        }

        registraModifica(utente, TipoModifica.INSERIMENTO, "utente",
                email + " (" + ruolo.getEtichetta() + ")");

        Sessione.parcheggia(request, Attributi.PASSWORD_GENERATA, esito.getPassword());
        Sessione.parcheggia(request, Attributi.UTENTE_CREATO, email);
        redirect(request, response, "/utente");
    }

    private static String spiegazione(UserDAO.Esito.Stato stato, String email) {
        return switch (stato) {
            case NOME_UTENTE_PRESO ->
                    "«" + email + "» è già il nome utente di qualcun altro.";
            case PERSONA_GIA_COLLEGATA ->
                    "Quella persona ha già un account: non se ne possono avere due.";
            case DATI_MANCANTI ->
                    "Mancano dei dati, oppure quella persona non esiste più.";
            default ->
                    "Creazione non riuscita: il database ha rifiutato la scrittura. "
                  + "Il motivo è nel log del server. Non è stato creato niente.";
        };
    }

    private void indietro(HttpServletRequest request, HttpServletResponse response,
                          String avviso) throws ServletException, IOException {

        if (avviso != null) {
            request.setAttribute(Attributi.AVVISO, avviso);
            request.setAttribute(Attributi.AVVISO_OK, Boolean.FALSE);
        }
        prepara(request);
        requestRedirect(request, response, Pages.UTENTE);
    }

    // Indirizzo mail plausibile
    private static boolean indirizzoValido(String email) {
        return email.matches("[^@\\s]+@[^@\\s.]+(\\.[^@\\s.]+)+");
    }

    private static Role ruolo(String valore) {
        if (valore == null) {
            return null;
        }
        for (Role r : Role.values()) {
            if (r.name().equalsIgnoreCase(valore.trim())) {
                return r;
            }
        }
        return null;
    }

    private static String testo(HttpServletRequest request, String nome) {
        String valore = request.getParameter(nome);
        if (valore == null) {
            return null;
        }
        String pulito = valore.trim();
        return pulito.isEmpty() ? null : pulito;
    }

    private static long id(String valore) {
        if (valore == null || !valore.matches("\\d{1,18}")) {
            return 0;
        }
        return Long.parseLong(valore);
    }
}
