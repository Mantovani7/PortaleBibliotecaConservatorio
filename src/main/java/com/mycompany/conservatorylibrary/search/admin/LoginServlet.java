package com.mycompany.conservatorylibrary.search.admin;

import com.mycompany.conservatorylibrary.model.User;
import com.mycompany.conservatorylibrary.persistent.dao.LogDAO;
import com.mycompany.conservatorylibrary.persistent.dao.UserDAO;
import com.mycompany.conservatorylibrary.web.AbstractPortalServlet;
import com.mycompany.conservatorylibrary.web.util.Attributi;
import com.mycompany.conservatorylibrary.web.util.Pages;
import com.mycompany.conservatorylibrary.web.util.Sessione;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// L'accesso del personale della biblioteca
public class LoginServlet extends AbstractPortalServlet {

    private static final String DOPO_ACCESSO = "/Home";
    private static final String CAMBIO_PASSWORD = "/Password";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        User collegato = Sessione.utente(request);
        if (collegato != null) {
            redirect(request, response, destinazione(collegato));
            return;
        }

        response.setHeader("Cache-Control", "no-store");
        requestRedirect(request, response, Pages.LOGIN);
    }

    // Verifica
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String username = request.getParameter(Attributi.USERNAME);
        String password = request.getParameter(Attributi.PASSWORD);

        UserDAO userDAO = factoryDAO.getUserDAO();
        LogDAO logDAO = factoryDAO.getLogDAO();
        User utente = userDAO.login(username, password);

        if (utente == null) {
            logDAO.fallito();
            request.setAttribute(Attributi.ERRORE, true);
            response.setHeader("Cache-Control", "no-store");
            requestRedirect(request, response, Pages.LOGIN);
            return;
        }

        Sessione.apri(request, utente);
        logDAO.accesso(utente.getId());
        redirect(request, response, destinazione(utente));
    }

    private static String destinazione(User utente) {
        return utente.isNuovo() ? CAMBIO_PASSWORD : DOPO_ACCESSO;
    }
}
