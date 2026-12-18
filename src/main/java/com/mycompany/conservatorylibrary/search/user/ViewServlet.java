package com.mycompany.conservatorylibrary.search.user;

import com.mycompany.conservatorylibrary.model.DocumentoDettagliato;
import com.mycompany.conservatorylibrary.persistent.dao.DocumentDAO;
import com.mycompany.conservatorylibrary.web.AbstractPortalServlet;
import com.mycompany.conservatorylibrary.web.util.Attributi;
import com.mycompany.conservatorylibrary.web.util.Copertine;
import com.mycompany.conservatorylibrary.web.util.Pages;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// La scheda di un documento
public class ViewServlet extends AbstractPortalServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        DocumentDAO documentDAO = factoryDAO.getDocumentDAO();
        String isbn = request.getParameter(Attributi.ISBN);
        if (isbn != null && !isbn.isBlank()) {
            long id = documentDAO.idDaIsbn(isbn);
            if (id == 0) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            redirect(request, response, "/documento?id=" + id);
            return;
        }

        long id = idValido(request.getParameter(Attributi.ID));
        if (id == 0) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        DocumentoDettagliato documento = documentDAO.dettaglio(id);
        if (documento == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        request.setAttribute(Attributi.DOCUMENTO, documento);
        request.setAttribute(Attributi.COPERTINA, Copertine.indirizzo(documento));

        requestRedirect(request, response, Pages.VIEW);
    }

    private static long idValido(String valore) {
        if (valore == null || !valore.matches("\\d{1,18}")) {
            return 0;
        }
        return Long.parseLong(valore);
    }
}
