package com.mycompany.conservatorylibrary.search.admin;

import com.mycompany.conservatorylibrary.web.AbstractPortalServlet;
import com.mycompany.conservatorylibrary.web.util.Sessione;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// Chiusura della sessione e torna alla home
public class LogoutServlet extends AbstractPortalServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Sessione.chiudi(request);
        redirect(request, response, "/");
    }
}
