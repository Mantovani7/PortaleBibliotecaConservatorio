package com.mycompany.conservatorylibrary.search.admin;

import com.mycompany.conservatorylibrary.model.User;
import com.mycompany.conservatorylibrary.web.AbstractAdminServlet;
import com.mycompany.conservatorylibrary.web.util.Pages;
import com.mycompany.conservatorylibrary.web.util.Sessione;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// La home dell'area riservata, /Home.
public class GestioneServlet extends AbstractAdminServlet {

    @Override
    protected void mostra(HttpServletRequest request, HttpServletResponse response, User utente) throws ServletException, IOException {

        // Se si arriva da un reindirizzamento dopo una scrittura, il messaggio è in sessione, lo si prende e lo si toglie
        Sessione.consumaAvviso(request);
        requestRedirect(request, response, Pages.GESTIONE);
    }
}
