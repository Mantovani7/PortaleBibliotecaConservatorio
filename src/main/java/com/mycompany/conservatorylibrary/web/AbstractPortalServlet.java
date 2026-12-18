package com.mycompany.conservatorylibrary.web;

import com.mycompany.conservatorylibrary.persistent.DAOFactory;
import com.mycompany.conservatorylibrary.web.util.Attributi;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public abstract class AbstractPortalServlet extends HttpServlet {

    protected DAOFactory factoryDAO;
    
    // Recupera la DAOFactory condivisa, creata all'avvio
    @Override
    public void init() throws ServletException {
        Object attribute = getServletContext().getAttribute(Attributi.DAO_FACTORY);
        if (!(attribute instanceof DAOFactory)) {
            throw new ServletException("DAOFactory assente dal contesto applicativo: "
                    + "AppContextListener non e' stato eseguito.");
        }
        this.factoryDAO = (DAOFactory) attribute;
    }
    
    // Redirect verso un'altra pagina dell'applicazione
    protected void redirect(HttpServletRequest request, HttpServletResponse response, String path) throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }
    // RequestDispatcer
    protected void requestRedirect(HttpServletRequest request, HttpServletResponse response, String path) throws IOException, ServletException {
        request.getRequestDispatcher(path).forward(request, response);
    }

}
