package com.mycompany.conservatorylibrary.web;

import com.mycompany.conservatorylibrary.model.Role;
import com.mycompany.conservatorylibrary.model.TipoModifica;
import com.mycompany.conservatorylibrary.model.User;
import com.mycompany.conservatorylibrary.web.util.Sessione;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// Radice delle servlet dell'area riservata.
public abstract class AbstractAdminServlet extends AbstractPortalServlet {

    // Cointrollo accesso
    @Override
    protected final void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User utente = autorizza(request, response);
        if (utente != null) {
            mostra(request, response, utente);
        }
    }

    @Override
    protected final void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User utente = autorizza(request, response);
        if (utente != null) {
            salva(request, response, utente);
        }
    }

    // Verifica sessione e ruolo.
    private User autorizza(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        User utente = Sessione.utente(request);

        if (utente == null) {
            registraNegato(0);
            redirect(request, response, "/Login");
            return null;
        }

        if (soloAmministratore() && utente.getRuolo() != Role.ADMIN) {
            registraNegato(utente.getId());
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }

        if (utente.isNuovo() && !consentitaAUtenteNuovo()) {
            redirect(request, response, "/Password");
            return null;
        }

        response.setHeader("Cache-Control", "no-store");
        return utente;
    }

    // Scrittura nel registro il tentativo rifiutato.
    private void registraNegato(long utenteId) {
        factoryDAO.getLogDAO().negato(utenteId);
    }

    // Scrive una modifica appena avvenuta
    protected void registraModifica(User utente, TipoModifica azione,
                                    String oggetto, String testo) {
        factoryDAO.getLogDAO().modifica(
                utente == null ? 0 : utente.getId(), azione, oggetto, testo);
    }

    protected abstract void mostra(HttpServletRequest request, HttpServletResponse response,
                                   User utente) throws ServletException, IOException;

    protected void salva(HttpServletRequest request, HttpServletResponse response,
                         User utente) throws ServletException, IOException {
        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }

    // true nelle servlet che solo l'amministratore può aprire
    protected boolean soloAmministratore() {
        return false;
    }

    // true nella sola pagina di cambio password: unica cosa che un utente può fare al primo accesso
    protected boolean consentitaAUtenteNuovo() {
        return false;
    }
}
