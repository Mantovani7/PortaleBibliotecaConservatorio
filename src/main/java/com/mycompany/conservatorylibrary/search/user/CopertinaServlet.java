package com.mycompany.conservatorylibrary.search.user;

import com.mycompany.conservatorylibrary.api.FonteCopertine;
import com.mycompany.conservatorylibrary.web.AbstractPortalServlet;
import com.mycompany.conservatorylibrary.web.util.Copertine;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;

// Consegna le copertine:  /copertina?isbn=9781400040810&t=1
public class CopertinaServlet extends AbstractPortalServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // si prendono solo le crifre dell'isbn
        String isbn = FonteCopertine.soloCifre(request.getParameter("isbn"));
        long tipologia = tipologia(request.getParameter("t"));

        if (isbn.length() != 10 && isbn.length() != 13) {
            ripiego(request, response, tipologia);
            return;
        }

        Path file = Copertine.procura(isbn);
        if (file == null) {
            ripiego(request, response, tipologia);
            return;
        }

        response.setContentType("image/jpeg");
        response.setContentLengthLong(Files.size(file));
        // Un'immagine che non cambia mai, il browser può tenerla
        response.setHeader("Cache-Control", "public, max-age=31536000, immutable");
        Files.copy(file, response.getOutputStream());
    }

    private void ripiego(HttpServletRequest request, HttpServletResponse response, long tipologia)
            throws IOException {

        response.setHeader("Cache-Control", "no-store");

        String immagine = Copertine.ripiego(tipologia);
        if (getServletContext().getResource(immagine) == null) {
            immagine = Copertine.ripiegoGenerico();
        }
        redirect(request, response, immagine);
    }

    private static long tipologia(String valore) {
        if (valore == null || !valore.matches("\\d{1,18}")) {
            return 0;
        }
        return Long.parseLong(valore);
    }
}
