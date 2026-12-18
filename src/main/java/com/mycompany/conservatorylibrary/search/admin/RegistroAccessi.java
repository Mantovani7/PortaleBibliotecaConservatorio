package com.mycompany.conservatorylibrary.search.admin;

import com.mycompany.conservatorylibrary.model.User;
import com.mycompany.conservatorylibrary.model.VoceAccesso;
import com.mycompany.conservatorylibrary.web.AbstractAdminServlet;
import com.mycompany.conservatorylibrary.web.util.Attributi;
import com.mycompany.conservatorylibrary.web.util.Pages;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;

// Il registro degli accessi: chi è entrato,/uscito e chi ci ha provato
public class RegistroAccessi extends AbstractAdminServlet {

    // Numero di righe che si mostrano:
    private static final int QUANTE = 200;
    private static final String PREDEFINITA = "data";

    @Override
    protected boolean soloAmministratore() {
        return true;
    }

    @Override
    protected void mostra(HttpServletRequest request, HttpServletResponse response, User utente) throws ServletException, IOException {

        String colonna = colonna(request.getParameter(Attributi.COLONNA));
        boolean crescente = "asc".equals(request.getParameter(Attributi.VERSO));

        ArrayList<VoceAccesso> righe = factoryDAO.getLogDAO().accessi(colonna, crescente, QUANTE);

        request.setAttribute(Attributi.ACCESSI, righe);
        request.setAttribute(Attributi.TOTALE, factoryDAO.getLogDAO().quantiAccessi());
        request.setAttribute(Attributi.COLONNA, colonna);
        request.setAttribute(Attributi.CRESCENTE, crescente);

        requestRedirect(request, response, Pages.LOG_ACCESSO);
    }

    private static String colonna(String valore) {
        if (valore == null) {
            return PREDEFINITA;
        }
        return switch (valore) {
            case "autore", "tipo", "data" -> valore;
            default -> PREDEFINITA;
        };
    }
}
