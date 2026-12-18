package com.mycompany.conservatorylibrary.api;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GoogleBooks implements FonteCopertine {

    private static final String SCHEDA = "https://www.googleapis.com/books/v1/volumes?q=isbn:%s&country=IT&key=%s";
    private static final Pattern MINIATURA = Pattern.compile("\"thumbnail\"\\s*:\\s*\"([^\"]+)\"");

    @Override
    public String nome() {
        return "Google Books";
    }

    @Override
    public boolean attiva() {
        return !Chiavi.GOOGLE_BOOKS.isEmpty();
    }

    @Override
    public byte[] copertina(String isbn) {

        String risposta = Rete.testoDi(String.format(SCHEDA, isbn, Chiavi.GOOGLE_BOOKS));
        if (risposta == null) {
            return null;
        }

        Matcher m = MINIATURA.matcher(risposta);
        if (!m.find()) {
            return null;
        }

        String indirizzo = m.group(1).replace("\\u0026", "&").replaceFirst("^http:", "https:");

        byte[] immagine = Rete.byteDi(indirizzo);
        return (immagine != null && immagine.length >= BYTE_MINIMI) ? immagine : null;
    }
}
