package com.mycompany.conservatorylibrary.search.admin;

import com.mycompany.conservatorylibrary.model.User;
import com.mycompany.conservatorylibrary.model.VoceModifica;
import com.mycompany.conservatorylibrary.web.AbstractAdminServlet;
import com.mycompany.conservatorylibrary.web.util.Attributi;
import com.mycompany.conservatorylibrary.web.util.Pages;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;

// Il registro delle modifiche
public class RegistroModifiche extends AbstractAdminServlet {

    // Nuemro di righe che si mostrano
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
        ArrayList<VoceModifica> righe = factoryDAO.getLogDAO().modifiche(colonna, crescente, QUANTE);
        request.setAttribute(Attributi.MODIFICHE, righe);
        request.setAttribute(Attributi.TOTALE, factoryDAO.getLogDAO().quanteModifiche());
        request.setAttribute(Attributi.COLONNA, colonna);
        request.setAttribute(Attributi.CRESCENTE, crescente);

        requestRedirect(request, response, Pages.LOG_MODIFICA);
    }

    private static String colonna(String valore) {
        if (valore == null) {
            return PREDEFINITA;
        }
        return switch (valore) {
            case "autore", "azione", "oggetto", "testo", "data" -> valore;
            default -> PREDEFINITA;
        };
    }
}
