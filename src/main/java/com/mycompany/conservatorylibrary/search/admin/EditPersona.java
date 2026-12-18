package com.mycompany.conservatorylibrary.search.admin;

import com.mycompany.conservatorylibrary.model.User;
import com.mycompany.conservatorylibrary.model.Contributore;
import com.mycompany.conservatorylibrary.model.TipoModifica;
import com.mycompany.conservatorylibrary.persistent.dao.PersonaDAO;
import com.mycompany.conservatorylibrary.web.AbstractAdminServlet;
import com.mycompany.conservatorylibrary.web.util.Attributi;
import com.mycompany.conservatorylibrary.web.util.Pages;
import com.mycompany.conservatorylibrary.web.util.Sessione;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;

public class EditPersona extends AbstractAdminServlet {

    private static final String ELIMINA = "elimina";
    private static final String INDIRIZZO = "/Persone";

    @Override
    protected void mostra(HttpServletRequest request, HttpServletResponse response, User utente) throws ServletException, IOException {

        Sessione.consumaAvviso(request);

        // Se l'inserimento precedente si è fermato su un omonimo, qui arrivano il nome proposto e le persone che gli somigliano
        Sessione.consuma(request, Attributi.SIMILI, Attributi.PROPOSTO, Attributi.PROPOSTO_2);

        request.setAttribute(Attributi.PERSONE, factoryDAO.getPersonaDAO().elenco());
        requestRedirect(request, response, Pages.PERSONE);
    }

    @Override
    protected void salva(HttpServletRequest request, HttpServletResponse response, User utente) throws ServletException, IOException {

        if (ELIMINA.equals(request.getParameter(Attributi.AZIONE))) {
            rimuovi(request, response, utente);
        } else {
            aggiungi(request, response, utente);
        }
    }

    private void aggiungi(HttpServletRequest request, HttpServletResponse response, User utente) throws ServletException, IOException {

        String nome = testo(request.getParameter(Attributi.NOME));
        String cognome = testo(request.getParameter(Attributi.COGNOME));

        if (nome.isEmpty() || cognome.isEmpty()) {
            esito(request, response, "Servono sia il nome sia il cognome.", false);
            return;
        }

        PersonaDAO personaDAO = factoryDAO.getPersonaDAO();

        if (!"si".equals(request.getParameter(Attributi.CONFERMA))) {
            ArrayList<Contributore> simili = personaDAO.simili(nome, cognome);
            if (!simili.isEmpty()) {
                Sessione.parcheggia(request, Attributi.SIMILI, simili);
                Sessione.parcheggia(request, Attributi.PROPOSTO, nome);
                Sessione.parcheggia(request, Attributi.PROPOSTO_2, cognome);
                redirect(request, response, INDIRIZZO);
                return;
            }
        }

        long id = personaDAO.aggiungi(nome, cognome);
        if (id == 0) {
            esito(request, response, "Inserimento non riuscito.", false);
            return;
        }
        registraModifica(utente, TipoModifica.INSERIMENTO, "persona",
                "«" + cognome + ", " + nome + "»");

        esito(request, response,
              "«" + cognome + ", " + nome + "» aggiunta.", true);
    }

    private void rimuovi(HttpServletRequest request, HttpServletResponse response,
                         User utente) throws ServletException, IOException {

        long id = idValido(request.getParameter(Attributi.ID));
        if (id == 0) {
            esito(request, response, "Persona non trovata.", false);
            return;
        }

        String chi = nomeDi(id);

        long esito = factoryDAO.getPersonaDAO().elimina(id);

        if (esito == PersonaDAO.HA_ACCOUNT) {
            esito(request, response,
                  "Non si può eliminare: è la persona di un account del sistema.", false);
        } else if (esito > 0) {
            esito(request, response,
                  "Non si può eliminare: compare in " + esito
                + (esito == 1 ? " documento." : " documenti."), false);
        } else if (esito < 0) {
            esito(request, response, "Eliminazione non riuscita.", false);
        } else {
            registraModifica(utente, TipoModifica.ELIMINAZIONE, "persona", chi);
            esito(request, response, "Persona eliminata.", true);
        }
    }
    
    private String nomeDi(long id) {
        for (Contributore p : factoryDAO.getPersonaDAO().elenco()) {
            if (p.getId() == id) {
                return "«" + p.getCognome() + ", " + p.getNome() + "»";
            }
        }
        return "#" + id;
    }

    // Chiusura dell'operazione di reindirizzando alla pagina con il messaggio
    private void esito(HttpServletRequest request, HttpServletResponse response, String messaggio, boolean riuscito) throws ServletException, IOException {
        Sessione.avviso(request, messaggio, riuscito);
        redirect(request, response, INDIRIZZO);
    }

    private static String testo(String valore) {
        return valore == null ? "" : valore.trim();
    }

    private static long idValido(String valore) {
        if (valore == null || !valore.matches("\\d{1,18}")) {
            return 0;
        }
        return Long.parseLong(valore);
    }
}
