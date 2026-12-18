package com.mycompany.conservatorylibrary.search.user;

import com.mycompany.conservatorylibrary.web.AbstractPortalServlet;
import com.mycompany.conservatorylibrary.web.util.Pages;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class Welcome extends AbstractPortalServlet{

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Reindirizzazione verso la pagina Home senza mostrare nessun URL     
        requestRedirect(request, response, Pages.HOME);
    }
}