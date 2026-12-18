package com.mycompany.conservatorylibrary.api;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class Chiavi {

    private Chiavi() {
    }

    private static final String FILE = "config/api.properties";

    public static final String GOOGLE_BOOKS;
    public static final String LIBRARY_THING;

    static {
        Properties p = new Properties();
        try (InputStream in = Chiavi.class.getClassLoader().getResourceAsStream(FILE)) {
            if (in != null) {
                p.load(in);
            }
        } catch (IOException e) {
            // Nessuna chiave: le fonti che ne hanno bisogno restano spente.
        }
        GOOGLE_BOOKS  = p.getProperty("google.books.key", "").trim();
        LIBRARY_THING = p.getProperty("librarything.key", "").trim();
    }
}
