package com.mycompany.conservatorylibrary.persistent;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class PostgreSqlConnectionManager implements ConnectionManager{
    
    private static final String CONFIG_FILE = "config/db.properties";
    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/ConservatoryLibrary";
    private static final String DEFAULT_USER = "postgres";
    private static final String DEFAULT_PASSWORD = "";

    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            // Se il driver manca, il fallimento si manifesta alla prima getConnection()
        }

        Properties props = new Properties();
        try (InputStream in = PostgreSqlConnectionManager.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            // Valgono i valori di default.
        }

        URL = props.getProperty("db.url", DEFAULT_URL);
        USER = props.getProperty("db.user", DEFAULT_USER);
        PASSWORD = props.getProperty("db.password", DEFAULT_PASSWORD);
    }

    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
