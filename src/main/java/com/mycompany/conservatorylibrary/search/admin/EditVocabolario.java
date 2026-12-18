package com.mycompany.conservatorylibrary.search.admin;

import com.mycompany.conservatorylibrary.model.Citta;
import com.mycompany.conservatorylibrary.model.Categoria;
import com.mycompany.conservatorylibrary.model.Editore;
import com.mycompany.conservatorylibrary.model.Tag;
import com.mycompany.conservatorylibrary.model.TipoModifica;
import com.mycompany.conservatorylibrary.model.Tipologia;
import com.mycompany.conservatorylibrary.model.User;
import com.mycompany.conservatorylibrary.persistent.dao.DataDAO;
import com.mycompany.conservatorylibrary.web.AbstractAdminServlet;
import com.mycompany.conservatorylibrary.web.AppContextListener;
import com.mycompany.conservatorylibrary.web.util.Attributi;
import com.mycompany.conservatorylibrary.web.util.Icone;
import com.mycompany.conservatorylibrary.web.util.Pages;
import com.mycompany.conservatorylibrary.web.util.Sessione;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Le voci di vocabolario /Vocabolario?tipo=tag|categoria|tipologia|editore|citta

@MultipartConfig(
        maxFileSize = Icone.BYTE_MASSIMI,
        maxRequestSize = Icone.BYTE_MASSIMI + 8192,
        fileSizeThreshold = 64 * 1024)

public class EditVocabolario extends AbstractAdminServlet {

    private static final String TAG = "tag";
    private static final String CATEGORIA = "categoria";
    private static final String TIPOLOGIA = "tipologia";
    private static final String EDITORE = "editore";
    private static final String CITTA = "citta";

    // valore dentina per la scrittura
    private static final String ALTRO = "altro";
    private static final String ELIMINA = "elimina";
    private static final String MODIFICA = "modifica";

    // Pagina del vocabolario scelto
    @Override
    protected void mostra(HttpServletRequest request, HttpServletResponse response, User utente) throws ServletException, IOException {

        Sessione.consumaAvviso(request);
        Sessione.consuma(request, Attributi.SIMILI, Attributi.PROPOSTO);

        if (EDITORE.equals(tipo(request))) {
            long id = idValido(request.getParameter(Attributi.MODIFICA));
            if (id > 0) {
                Editore editore = factoryDAO.getDataDAO().getEditore(id);
                if (editore == null) {
                    Sessione.avviso(request, "Quell'editore non esiste più", false);
                    redirect(request, response, "/Vocabolario?tipo=editore");
                    return;
                }
                request.setAttribute(Attributi.MODIFICA, editore);
            }
        }

        request.setAttribute(Attributi.TIPO, tipo(request));
        requestRedirect(request, response, Pages.VOCABOLARIO);
    }

    private static String tipo(HttpServletRequest request) {
        String tipo = request.getParameter(Attributi.TIPO);
        if (CATEGORIA.equals(tipo) || TIPOLOGIA.equals(tipo)
                || EDITORE.equals(tipo) || CITTA.equals(tipo)) {
            return tipo;
        }
        return TAG;
    }

    // Aggiunta o eliminazione
    @Override
    protected void salva(HttpServletRequest request, HttpServletResponse response, User utente) throws ServletException, IOException {

        try {
            String azione = request.getParameter(Attributi.AZIONE);
            if (ELIMINA.equals(azione)) {
                rimuovi(request, response, utente);
            } else if (MODIFICA.equals(azione)) {
                modifica(request, response, utente);
            } else {
                aggiungi(request, response, utente);
            }
        } catch (IllegalStateException e) {
            esito(request, response, utente,
                    "Immagine troppo grande: il limite \u00e8 10 MB.", false);
        }
    }

    //  Aggiunta
    private void aggiungi(HttpServletRequest request, HttpServletResponse response, User utente)
            throws ServletException, IOException {

        String tipo = tipo(request);
        String nome = request.getParameter(Attributi.NOME);

        if (nome == null || nome.isBlank()) {
            esito(request, response, utente, "Scrivi un nome.", false);
            return;
        }
        nome = nome.trim();
        DataDAO dataDAO = factoryDAO.getDataDAO();
        if (EDITORE.equals(tipo) && !"si".equals(request.getParameter(Attributi.CONFERMA))) {
            ArrayList<Editore> simili = dataDAO.similiEditore(nome);
            if (!simili.isEmpty()) {
                Sessione.parcheggia(request, Attributi.SIMILI, simili);
                Sessione.parcheggia(request, Attributi.PROPOSTO, nome);
                redirect(request, response, "/Vocabolario?tipo=" + tipo);
                return;
            }
        }

        long id = switch (tipo) {
            case CATEGORIA -> dataDAO.addCategoria(nome);
            case TIPOLOGIA -> dataDAO.addTipologia(nome);
            case EDITORE   -> dataDAO.addEditore(nome, cittaScelte(request, dataDAO));
            case CITTA     -> dataDAO.addCitta(nome);
            default -> dataDAO.addTag(nome);
        };

        if (id == DataDAO.ERRORE) {
            esito(request, response, utente,
                    "Inserimento non riuscito: il database ha rifiutato la scrittura. "
                  + "Il motivo è nel log del server.", false);
            return;
        }
        if (id == 0) {
            esito(request, response, utente, virgolette(nome) + " esiste già.", false);
            return;
        }

        String avviso = virgolette(nome) + " aggiunto.";
        if (TIPOLOGIA.equals(tipo)) {
            avviso = conIcona(request, id, nome);
        }

        registraModifica(utente, TipoModifica.INSERIMENTO, tipo, virgolette(nome));

        ricarica();
        esito(request, response, utente, avviso, true);
    }

    // Salva l'icona
    private String conIcona(HttpServletRequest request, long id, String nome)
            throws ServletException, IOException {

        Part parte;
        try {
            parte = request.getPart(Attributi.ICONA);
        } catch (Exception e) {
            return virgolette(nome) + " aggiunta, ma l\u2019icona non \u00e8 stata letta.";
        }

        if (parte == null || parte.getSize() == 0) {
            return virgolette(nome) + " aggiunta. Nessuna icona caricata: "
                 + "si userà quella generica.";
        }

        try (InputStream contenuto = parte.getInputStream()) {
            if (Icone.salva(id, contenuto)) {
                return virgolette(nome) + " aggiunta, con la sua icona.";
            }
        }
        
        return virgolette(nome) + " aggiunta, ma il file non è un PNG valido.";
    }

    //  Eliminazione
    private void rimuovi(HttpServletRequest request, HttpServletResponse response, User utente)
            throws ServletException, IOException {

        String tipo = tipo(request);
        long id = idValido(request.getParameter(Attributi.ID));

        if (id == 0) {
            esito(request, response, utente, "Voce non trovata.", false);
            return;
        }
        
        DataDAO dataDAO = factoryDAO.getDataDAO();
        String nome = nomeVoce(tipo, id, dataDAO);

        long usata = switch (tipo) {
            case CATEGORIA -> dataDAO.removeCategoria(id);
            case TIPOLOGIA -> dataDAO.removeTipologia(id);
            case EDITORE   -> dataDAO.removeEditore(id);
            case CITTA     -> dataDAO.removeCitta(id);
            default -> dataDAO.removeTag(id);
        };

        if (usata > 0) {
            String cosa = CITTA.equals(tipo)
                    ? (usata == 1 ? " editore." : " editori.")
                    : (usata == 1 ? " documento." : " documenti.");
            esito(request, response, utente,
                    "Non si può eliminare: la usano " + usata + cosa, false);
            return;
        }
        if (usata < 0) {
            esito(request, response, utente, "Eliminazione non riuscita.", false);
            return;
        }

        if (TIPOLOGIA.equals(tipo)) {
            Icone.elimina(id);
        }

        registraModifica(utente, TipoModifica.ELIMINAZIONE, tipo, nome);

        ricarica();
        esito(request, response, utente, "Voce eliminata.", true);
    }

    // Le città da collegare all'editore che si sta inserendo
    private List<Long> cittaScelte(HttpServletRequest request, DataDAO dataDAO) {

        List<Long> scelte = new ArrayList<>();

        String[] tendine = request.getParameterValues(Attributi.CITTA_ID);
        if (tendine == null) {
            return scelte;
        }
        String[] caselle = request.getParameterValues(Attributi.CITTA_NUOVA);

        for (int i = 0; i < tendine.length; i++) {

            long id;
            if (ALTRO.equals(tendine[i])) {
                String nome = (caselle != null && i < caselle.length) ? caselle[i] : null;
                id = cittaNuova(nome, dataDAO);
            } else {
                id = idValido(tendine[i]);
            }

            if (id > 0 && !scelte.contains(id)) {
                scelte.add(id);
            }
        }
        return scelte;
    }
    
    // Aggiunta città
    private long cittaNuova(String nome, DataDAO dataDAO) {

        if (nome == null || nome.isBlank()) {
            return 0;
        }

        long id = dataDAO.addCitta(nome);
        if (id > 0) {
            ricarica();
            return id;
        }
        if (id == DataDAO.ERRORE) {
            return 0;
        }

        String cercata = nome.trim().toUpperCase(Locale.ITALIAN);
        for (Citta c : dataDAO.getCitta().keySet()) {
            if (c.getNome().equals(cercata)) {
                return c.getId();
            }
        }
        return 0;
    }

    //  Modifica di un editore
    private void modifica(HttpServletRequest request, HttpServletResponse response, User utente) throws ServletException, IOException {

        long id = idValido(request.getParameter(Attributi.ID));
        String nome = request.getParameter(Attributi.NOME);

        if (id == 0) {
            esito(request, response, utente, "Editore non trovato.", false);
            return;
        }
        if (nome == null || nome.isBlank()) {
            esito(request, response, utente, "Scrivi un nome.", false);
            return;
        }

        DataDAO dataDAO = factoryDAO.getDataDAO();
        Editore prima = dataDAO.getEditore(id);

        boolean fatto = dataDAO.aggiornaEditore(id, nome.trim(), cittaScelte(request, dataDAO));

        if (!fatto) {
            Sessione.avviso(request,
                  "Modifica non riuscita: " + virgolette(nome.trim())
                + " potrebbe essere giù il nome di un altro editore.", false);
            redirect(request, response, "/Vocabolario?tipo=editore&modifica=" + id);
            return;
        }

        registraModifica(utente, TipoModifica.MODIFICA, EDITORE,
                virgolette(nome.trim())
              + (prima == null || prima.getNome().equals(nome.trim())
                        ? "" : " (prima " + virgolette(prima.getNome()) + ")"));

        ricarica();
        esito(request, response, utente, virgolette(nome.trim()) + " aggiornato.", true);
    }

    private void ricarica() {
        AppContextListener.ricarica(getServletContext());
    }

    private void esito(HttpServletRequest request, HttpServletResponse response, User utente, String messaggio, boolean riuscito) throws ServletException, IOException {

        Sessione.avviso(request, messaggio, riuscito);
        redirect(request, response, "/Vocabolario?tipo=" + tipo(request));
    }

    private String nomeVoce(String tipo, long id, DataDAO dataDAO) {

        switch (tipo) {
            case EDITORE -> {
                Editore e = dataDAO.getEditore(id);
                if (e != null) {
                    return virgolette(e.getNome());
                }
            }
            case CATEGORIA -> {
                for (Categoria c : dataDAO.getCategoria()) {
                    if (c.getId() == id) {
                        return virgolette(c.getNome());
                    }
                }
            }
            case TIPOLOGIA -> {
                for (Tipologia t : dataDAO.getNumberOfType().keySet()) {
                    if (t.getId() == id) {
                        return virgolette(t.getNome());
                    }
                }
            }
            case CITTA -> {
                for (Citta c : dataDAO.getCitta().keySet()) {
                    if (c.getId() == id) {
                        return virgolette(c.getNome());
                    }
                }
            }
            default -> {
                for (Tag t : dataDAO.getTag()) {
                    if (t.getId() == id) {
                        return virgolette(t.getNome());
                    }
                }
            }
        }
        return "#" + id;
    }

    private static String virgolette(String testo) {
        return "«" + testo + "»";
    }

    private static long idValido(String valore) {
        if (valore == null || !valore.matches("\\d{1,18}")) {
            return 0;
        }
        return Long.parseLong(valore);
    }
}
