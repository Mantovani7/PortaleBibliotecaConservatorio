package com.mycompany.conservatorylibrary.search.admin;

import com.mycompany.conservatorylibrary.model.TipoModifica;
import com.mycompany.conservatorylibrary.model.User;
import com.mycompany.conservatorylibrary.persistent.dao.UserDAO;
import com.mycompany.conservatorylibrary.persistent.jdbc.JdbcUserDAO;
import com.mycompany.conservatorylibrary.web.AbstractAdminServlet;
import com.mycompany.conservatorylibrary.web.util.Attributi;
import com.mycompany.conservatorylibrary.web.util.Pages;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// Il cambio password del primo login
public class PasswordServlet extends AbstractAdminServlet {

    @Override
    protected boolean consentitaAUtenteNuovo() {
        return true;
    }
    
    @Override
    protected void mostra(HttpServletRequest request, HttpServletResponse response, User utente) throws ServletException, IOException {
        request.setAttribute(Attributi.OBBLIGATORIO, utente.isNuovo());
        requestRedirect(request, response, Pages.PASSWORD);
    }

    // Cambio
    @Override
    protected void salva(HttpServletRequest request, HttpServletResponse response, User utente) throws ServletException, IOException {

        String attuale = request.getParameter(Attributi.PASSWORD_ATTUALE);
        String nuova   = request.getParameter(Attributi.PASSWORD_NUOVA);
        String conferma = request.getParameter(Attributi.PASSWORD_CONFERMA);

        String errore = controlla(attuale, nuova, conferma);

        if (errore == null) {
            UserDAO userDAO = factoryDAO.getUserDAO();
            if (userDAO.changePassword(utente.getId(), attuale, nuova)) {
                utente.setNuovo(false);
                registraModifica(utente, TipoModifica.MODIFICA, "password", "cambio della propria password");
                redirect(request, response, "/Home");
                return;
            }
            errore = "La password attuale non è corretta.";
        }

        request.setAttribute(Attributi.ERRORE, errore);
        mostra(request, response, utente);
    }

    private static String controlla(String attuale, String nuova, String conferma) {

        if (attuale == null || attuale.isEmpty()
                || nuova == null || nuova.isEmpty()
                || conferma == null || conferma.isEmpty()) {
            return "Compila tutti e tre i campi.";
        }
        if (!nuova.equals(conferma)) {
            return "Le due nuove password non coincidono.";
        }
        if (nuova.length() < JdbcUserDAO.LUNGHEZZA_MINIMA) {
            return "La nuova password deve avere almeno "
                    + JdbcUserDAO.LUNGHEZZA_MINIMA + " caratteri.";
        }
        if (nuova.equals(attuale)) {
            return "La nuova password deve essere diversa da quella attuale.";
        }
        return null;
    }
}
