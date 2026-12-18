package com.mycompany.conservatorylibrary.web;

import com.mycompany.conservatorylibrary.model.User;
import com.mycompany.conservatorylibrary.persistent.DAOFactory;
import com.mycompany.conservatorylibrary.persistent.dao.LogDAO;
import com.mycompany.conservatorylibrary.web.util.Attributi;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import java.time.Instant;

//Registra la fine di una sessione.
@WebListener
public class SessioneListener implements HttpSessionListener {

    @Override
    public void sessionDestroyed(HttpSessionEvent evento) {

        HttpSession sessione = evento.getSession();

        Object attributo = sessione.getAttribute(Attributi.UTENTE);
        if (!(attributo instanceof User utente)) {
            return;
        }

        Object factory = sessione.getServletContext().getAttribute(Attributi.DAO_FACTORY);
        if (!(factory instanceof DAOFactory daoFactory)) {
            return;
        }
        LogDAO logDAO = daoFactory.getLogDAO();

        if (Boolean.TRUE.equals(sessione.getAttribute(Attributi.USCITA_VOLONTARIA))) {
            logDAO.uscita(utente.getId());
        } else {
            logDAO.scadenza(utente.getId(), ultimaAttivita(sessione));
        }
    }

    // Ultima attività
    private static Instant ultimaAttivita(HttpSession sessione) {
        try {
            return Instant.ofEpochMilli(sessione.getLastAccessedTime());
        } catch (IllegalStateException e) {
            return Instant.now();
        }
    }
}
