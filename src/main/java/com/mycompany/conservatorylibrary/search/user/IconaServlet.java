package com.mycompany.conservatorylibrary.search.user;

import com.mycompany.conservatorylibrary.web.AbstractPortalServlet;
import com.mycompany.conservatorylibrary.web.util.Icone;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// Consegna l'icona di una tipologia:  /icona?t=1
public class IconaServlet extends AbstractPortalServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        long tipologia = tipologia(request.getParameter("t"));

        if (Icone.caricata(tipologia)) {
            Path file = Icone.file(tipologia);
            response.setContentType("image/png");
            response.setContentLengthLong(Files.size(file));
            response.setHeader("Cache-Control", "public, max-age=3600");
            Files.copy(file, response.getOutputStream());
            return;
        }

        response.setHeader("Cache-Control", "no-store");
        redirect(request, response, Icone.generica());
    }

    private static long tipologia(String valore) {
        if (valore == null || !valore.matches("\\d{1,18}")) {
            return 0;
        }
        return Long.parseLong(valore);
    }
}
