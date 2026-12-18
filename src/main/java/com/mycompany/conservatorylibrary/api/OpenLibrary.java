package com.mycompany.conservatorylibrary.api;

public class OpenLibrary implements FonteCopertine {

    private static final String INDIRIZZO = "https://covers.openlibrary.org/b/isbn/%s-M.jpg?default=false";

    @Override
    public String nome() {
        return "Open Library";
    }

    @Override
    public byte[] copertina(String isbn) {
        byte[] immagine = Rete.byteDi(String.format(INDIRIZZO, isbn));
        return (immagine != null && immagine.length >= BYTE_MINIMI) ? immagine : null;
    }
}
