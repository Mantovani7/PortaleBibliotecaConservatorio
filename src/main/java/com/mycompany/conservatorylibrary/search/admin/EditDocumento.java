package com.mycompany.conservatorylibrary.search.admin;

import com.mycompany.conservatorylibrary.model.Contributore;
import com.mycompany.conservatorylibrary.model.DocumentoDettagliato;
import com.mycompany.conservatorylibrary.model.NuovoDocumento;
import com.mycompany.conservatorylibrary.model.TipoModifica;
import com.mycompany.conservatorylibrary.model.User;
import com.mycompany.conservatorylibrary.persistent.dao.DocumentDAO;
import com.mycompany.conservatorylibrary.persistent.dao.PersonaDAO;
import com.mycompany.conservatorylibrary.web.AbstractAdminServlet;
import com.mycompany.conservatorylibrary.web.AppContextListener;
import com.mycompany.conservatorylibrary.web.util.Attributi;
import com.mycompany.conservatorylibrary.web.util.ModuloDocumento;
import com.mycompany.conservatorylibrary.web.util.Pages;
import com.mycompany.conservatorylibrary.web.util.Sessione;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;

// Modifica ed eliminazione di un documento

public class EditDocumento extends AbstractAdminServlet {

    private static final String ELIMINA = "elimina";
    private static final String DOPO_ELIMINAZIONE = "/Home";

    @Override
    protected void mostra(HttpServletRequest request, HttpServletResponse response, User utente) throws ServletException, IOException {

        long id = idValido(request.getParameter(Attributi.ID));
        NuovoDocumento bozza = (id == 0) ? null : factoryDAO.getDocumentDAO().bozza(id);

        if (bozza == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Sessione.consumaAvviso(request);
        prepara(request, bozza);
        requestRedirect(request, response, Pages.INSERIMENTO);
    }

    // POst salvataggio o eliminazione
    @Override
    protected void salva(HttpServletRequest request, HttpServletResponse response,
                         User utente) throws ServletException, IOException {

        if (ELIMINA.equals(request.getParameter(Attributi.AZIONE))) {
            rimuovi(request, response, utente);
            return;
        }
        aggiorna(request, response, utente);
    }

    // Salvataggio delle modifiche
    private void aggiorna(HttpServletRequest request, HttpServletResponse response,
                          User utente) throws ServletException, IOException {

        long id = idValido(request.getParameter(Attributi.ID));
        if (id == 0) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        NuovoDocumento bozza = ModuloDocumento.leggi(request, id);

        String manca = bozza.cosaManca();
        if (manca != null) {
            indietro(request, response, bozza,
                    "Manca " + manca + ": senza non si può salvare.");
            return;
        }

        if (!"si".equals(request.getParameter(Attributi.CONFERMA))) {
            ArrayList<Contributore> simili = omonimi(bozza);
            if (!simili.isEmpty()) {
                request.setAttribute(Attributi.SIMILI, simili);
                indietro(request, response, bozza, null);
                return;
            }
        }

        long esito = factoryDAO.getDocumentDAO().aggiorna(bozza);

        if (esito == DocumentDAO.ERRORE) {
            indietro(request, response, bozza,
                    "Salvataggio non riuscito: il database ha rifiutato la scrittura. "
                  + "Il motivo è nel log del server. Non è stato cambiato niente.");
            return;
        }

        if (esito == 0) {
            indietro(request, response, bozza,
                    "Quell’ISBN appartiene già a un altro documento "
                  + "dell’archivio: non è stato cambiato niente.");
            return;
        }

        /* Editori e persone nuove sono entrati insieme alla modifica, e il
           titolo puo' essere cambiato: senza questa chiamata resterebbero
           invisibili nelle tendine di tutte le altre pagine fino al riavvio
           di Tomcat. */
        AppContextListener.ricarica(getServletContext());

        registraModifica(utente, TipoModifica.MODIFICA, "documento",
                "«" + bozza.getTitolo() + "» (ISBN " + bozza.getIsbn() + ")");

        Sessione.avviso(request,
                "«" + bozza.getTitolo() + "» aggiornato.", true);
        redirect(request, response, "/documento?id=" + id);
    }

    // Rimanda al modulo con dentro quello che era stato scritto
    private void indietro(HttpServletRequest request, HttpServletResponse response,
                          NuovoDocumento bozza, String avviso)
            throws ServletException, IOException {

        if (avviso != null) {
            request.setAttribute(Attributi.AVVISO, avviso);
            request.setAttribute(Attributi.AVVISO_OK, Boolean.FALSE);
        }
        prepara(request, bozza);
        requestRedirect(request, response, Pages.INSERIMENTO);
    }

    private void prepara(HttpServletRequest request, NuovoDocumento bozza) {
        ModuloDocumento.prepara(request, null, bozza, factoryDAO.getPersonaDAO());
    }

    // Le persone già in archivio che si chiamano come quelle che si sta per creare
    private ArrayList<Contributore> omonimi(NuovoDocumento bozza) {

        ArrayList<Contributore> trovati = new ArrayList<>();
        PersonaDAO personaDAO = factoryDAO.getPersonaDAO();

        for (NuovoDocumento.Contributo contributo : bozza.getContributi()) {
            if (contributo.daCreare()) {
                trovati.addAll(personaDAO.simili(contributo.getNome(), contributo.getCognome()));
            }
        }
        return trovati;
    }

    //  Eliminazione
    private void rimuovi(HttpServletRequest request, HttpServletResponse response,
                         User utente) throws IOException {

        long id = idValido(request.getParameter(Attributi.ID));
        DocumentoDettagliato documento = (id == 0)
                ? null : factoryDAO.getDocumentDAO().dettaglio(id);

        if (documento == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String titolo = documento.getTitolo();

        long copie = factoryDAO.getDocumentDAO().elimina(id);

        if (copie < 0) {
            Sessione.avviso(request,
                    "Eliminazione non riuscita: il documento potrebbe essere "
                  + "già stato tolto da qualcun altro.", false);
        } else {
            AppContextListener.ricarica(getServletContext());
            registraModifica(utente, TipoModifica.ELIMINAZIONE, "documento",
                    "«" + titolo + "»"
                  + (copie == 0 ? ", senza copie"
                                : (copie == 1 ? ", una copia" : ", " + copie + " copie")));

            Sessione.avviso(request, messaggio(titolo, copie), true);
        }

        redirect(request, response, DOPO_ELIMINAZIONE);
    }

    // Messaggio eliminazione
    private static String messaggio(String titolo, long copie) {
        String testo = "Eliminato «" + titolo + "»";
        if (copie == 0) {
            return testo + ". Non aveva copie registrate.";
        }
        if (copie == 1) {
            return testo + " e la sua copia.";
        }
        return testo + " e le sue " + copie + " copie.";
    }

    private static long idValido(String valore) {
        if (valore == null || !valore.matches("\\d{1,18}")) {
            return 0;
        }
        return Long.parseLong(valore);
    }
}
