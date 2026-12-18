package com.mycompany.conservatorylibrary.persistent.jdbc;

import com.mycompany.conservatorylibrary.persistent.ConnectionManager;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public abstract class AbstractJdbcDAO {

    protected final ConnectionManager connectionManager;

    protected AbstractJdbcDAO(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    //Apre una connessione
    protected Connection openConnection() throws SQLException {
        return connectionManager.getConnection();
    }

    // Istante corrente, usato da tutte le scritture con timestamp
    protected Timestamp now() {
        return Timestamp.valueOf(LocalDateTime.now());
    }
}
