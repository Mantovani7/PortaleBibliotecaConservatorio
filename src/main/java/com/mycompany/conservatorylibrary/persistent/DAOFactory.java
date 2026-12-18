package com.mycompany.conservatorylibrary.persistent;

import com.mycompany.conservatorylibrary.persistent.dao.DataDAO;
import com.mycompany.conservatorylibrary.persistent.dao.DocumentDAO;
import com.mycompany.conservatorylibrary.persistent.dao.LogDAO;
import com.mycompany.conservatorylibrary.persistent.dao.PersonaDAO;
import com.mycompany.conservatorylibrary.persistent.dao.SearchDAO;
import com.mycompany.conservatorylibrary.persistent.dao.UserDAO;

public interface DAOFactory {
    UserDAO getUserDAO();
    SearchDAO getSearchDAO();
    DocumentDAO getDocumentDAO();
    DataDAO getDataDAO();
    LogDAO getLogDAO();
    PersonaDAO getPersonaDAO();
}
