package com.mycompany.conservatorylibrary.search.admin;

import com.mycompany.conservatorylibrary.api.Cataloghi;
import com.mycompany.conservatorylibrary.api.Scheda;
import com.mycompany.conservatorylibrary.model.Contributore;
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

// L'inserimento di un documento nuovo
public class InserisciDocumento extends AbstractAdminServlet {

    // Azione del tasto che interroga i cataloghi
    private static final String CERCA = "cerca";

    @Override
    protected void mostra(HttpServletRequest request, HttpServletResponse response, User utente) throws ServletException, IOException {

        Sessione.consumaAvviso(request);

        Scheda scheda = interroga(request, request.getParameter(Attributi.ISBN));
        prepara(request, scheda);
        requestRedirect(request, response, Pages.INSERIMENTO);
    }

    // Richiesta ai cataloghi dato l'ISBN
    private Scheda interroga(HttpServletRequest request, String isbn) {

        if (isbn == null || isbn.isBlank()) {
            return null;
        }

        Scheda scheda = Cataloghi.cerca(isbn);
        if (scheda != null) {
            request.setAttribute(Attributi.SCHEDA, scheda);
        } else {
            request.setAttribute(Attributi.NON_TROVATO, Boolean.TRUE);
        }
        return scheda;
    }

    private void prepara(HttpServletRequest request, Scheda scheda) {
        ModuloDocumento.prepara(request, scheda, null, factoryDAO.getPersonaDAO());
    }

    // Scrittura
    @Override
    protected void salva(HttpServletRequest request, HttpServletResponse response, User utente) throws ServletException, IOException {

        if (CERCA.equals(request.getParameter(Attributi.AZIONE))) {
            Scheda scheda = interroga(request, request.getParameter(Attributi.ISBN));
            prepara(request, scheda);
            requestRedirect(request, response, Pages.INSERIMENTO);
            return;
        }

        NuovoDocumento bozza = ModuloDocumento.leggi(request, 0);
        String manca = bozza.cosaManca();
        
        if (manca != null) {
            indietro(request, response, "Manca " + manca + ": senza non si può salvare.");
            return;
        }

        if (!"si".equals(request.getParameter(Attributi.CONFERMA))) {
            ArrayList<Contributore> simili = omonimi(bozza);
            if (!simili.isEmpty()) {
                request.setAttribute(Attributi.SIMILI, simili);
                indietro(request, response, null);
                return;
            }
        }

        DocumentDAO documentDAO = factoryDAO.getDocumentDAO();
        long id = documentDAO.inserisci(bozza);

        if (id == DocumentDAO.ERRORE) {
            indietro(request, response,
                    "Salvataggio non riuscito: il database ha rifiutato la scrittura. "
                  + "Il motivo è nel log del server. Non è stato inserito niente.");
            return;
        }

        if (id == 0) {
            long esistente = documentDAO.idDaIsbn(bozza.getIsbn());
            Sessione.avviso(request,
                    "Questo ISBN è già in archivio: il documento c’è di già.",
                    false);
            redirect(request, response, esistente > 0
                    ? "/documento?id=" + esistente
                    : "/Inserimento");
            return;
        }

        AppContextListener.ricarica(getServletContext());
        int copie = bozza.getCopie().size();

        registraModifica(utente, TipoModifica.INSERIMENTO, "documento",
                "«" + bozza.getTitolo() + "» (ISBN " + bozza.getIsbn() + "), "
              + (copie == 1 ? "una copia" : copie + " copie"));

        Sessione.avviso(request,
                "«" + bozza.getTitolo() + "» inserito, con "
              + (copie == 1 ? "una copia." : copie + " copie."), true);
        redirect(request, response, "/documento?id=" + id);
    }

    private void indietro(HttpServletRequest request, HttpServletResponse response,
                          String avviso) throws ServletException, IOException {

        if (avviso != null) {
            request.setAttribute(Attributi.AVVISO, avviso);
            request.setAttribute(Attributi.AVVISO_OK, Boolean.FALSE);
        }
        prepara(request, null);
        requestRedirect(request, response, Pages.INSERIMENTO);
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
}
