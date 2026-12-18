package com.mycompany.conservatorylibrary.web;

import com.mycompany.conservatorylibrary.persistent.ConnectionManager;
import com.mycompany.conservatorylibrary.persistent.DAOFactory;
import com.mycompany.conservatorylibrary.persistent.JdbcDAOFactory;
import com.mycompany.conservatorylibrary.persistent.PostgreSqlConnectionManager;
import com.mycompany.conservatorylibrary.persistent.dao.DataDAO;
import com.mycompany.conservatorylibrary.web.util.Attributi;
import com.mycompany.conservatorylibrary.web.util.Copertine;
import com.mycompany.conservatorylibrary.web.util.Icone;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;

@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ConnectionManager connectionManager = new PostgreSqlConnectionManager();
        DAOFactory daoFactory = new JdbcDAOFactory(connectionManager);

        // si inserisce dentro la memoria la factory con le connessioni al db
        ServletContext context = sce.getServletContext();
        context.setAttribute(Attributi.DAO_FACTORY, daoFactory);

        // dove finiscono le icone caricate: dentro l'applicazione, in img/
        Icone.inizializza(context);

        // primo caricamento dei dati di riferimento
        ricarica(context);
    }

    // presa dei dati per la Home page
    public static void ricarica(ServletContext context) {
        DAOFactory factory = (DAOFactory) context.getAttribute(Attributi.DAO_FACTORY);
        if (factory == null) {
            System.out.println("[ERROR][FACTORY]");
            return;
        }

        try {
            DataDAO dataDAO = factory.getDataDAO();
            context.setAttribute(Attributi.CATEGORIE, dataDAO.getCategoria());
            context.setAttribute(Attributi.TAG, dataDAO.getTag());
            context.setAttribute(Attributi.SH, dataDAO.getSh());
            context.setAttribute(Attributi.TIPOLOGIE, dataDAO.getNumberOfType());
            context.setAttribute(Attributi.EDITORI, dataDAO.getEditori());
            context.setAttribute(Attributi.CITTA, dataDAO.getCitta());
        } catch (RuntimeException e) {
            System.out.println("[ERROR][MEMORIA CENTRALE HOME PAGE][" + e + "]");
        }
        System.out.println("[SUCCESS]");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // Si ferma la coda che scarica le copertine, altrimenti resta un
        // thread in piedi a ogni ricarica del contesto.
        Copertine.chiudi();

        // Si toglie il driver al chiudersi dell'applicazione
        Enumeration<Driver> driver = DriverManager.getDrivers();
        while (driver.hasMoreElements()) {
            Driver d = driver.nextElement();
            if (d.getClass().getClassLoader() == getClass().getClassLoader()) {
                try {
                    DriverManager.deregisterDriver(d);
                } catch (SQLException e) {
                    sce.getServletContext().log("Driver non deregistrato", e);
                }
            }
        }
    }
}
