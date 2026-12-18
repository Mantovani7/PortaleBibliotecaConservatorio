package com.mycompany.conservatorylibrary.persistent;

import com.mycompany.conservatorylibrary.persistent.dao.DataDAO;
import com.mycompany.conservatorylibrary.persistent.dao.DocumentDAO;
import com.mycompany.conservatorylibrary.persistent.dao.LogDAO;
import com.mycompany.conservatorylibrary.persistent.dao.PersonaDAO;
import com.mycompany.conservatorylibrary.persistent.dao.SearchDAO;
import com.mycompany.conservatorylibrary.persistent.dao.UserDAO;
import com.mycompany.conservatorylibrary.persistent.jdbc.AbstractJdbcDAO;
import com.mycompany.conservatorylibrary.persistent.jdbc.JdbcDataDAO;
import com.mycompany.conservatorylibrary.persistent.jdbc.JdbcDocumentDAO;
import com.mycompany.conservatorylibrary.persistent.jdbc.JdbcUserDAO;
import com.mycompany.conservatorylibrary.persistent.jdbc.JdbcSearchDAO;
import com.mycompany.conservatorylibrary.persistent.jdbc.JdbcLogDAO;
import com.mycompany.conservatorylibrary.persistent.jdbc.JdbcPersonaDAO;

public class JdbcDAOFactory implements DAOFactory{
    private final UserDAO userDAO;
    private final SearchDAO searchDAO;
    private final DocumentDAO documentDAO;
    private final DataDAO dataDAO;
    private final LogDAO logDAO;
    private final PersonaDAO personaDAO;
    
    public JdbcDAOFactory(ConnectionManager conn){
        userDAO = new JdbcUserDAO(conn);
        searchDAO = new JdbcSearchDAO(conn);
        documentDAO = new JdbcDocumentDAO(conn);
        dataDAO = new JdbcDataDAO(conn);
        logDAO = new JdbcLogDAO(conn);
        personaDAO = new JdbcPersonaDAO(conn);
    }

    @Override
    public UserDAO getUserDAO() {
        return userDAO;
    }

    @Override
    public SearchDAO getSearchDAO() {
        return searchDAO;
    }

    @Override
    public DocumentDAO getDocumentDAO() {
        return documentDAO;
    }
    
    @Override
    public DataDAO getDataDAO() {
        return dataDAO;
    }

    @Override
    public LogDAO getLogDAO() {
        return logDAO;
    }

    @Override
    public PersonaDAO getPersonaDAO() {
        return personaDAO;
    }
}
