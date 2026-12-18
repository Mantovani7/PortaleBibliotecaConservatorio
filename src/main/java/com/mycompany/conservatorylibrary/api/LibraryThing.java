package com.mycompany.conservatorylibrary.api;

public class LibraryThing implements FonteCopertine {

    private static final String INDIRIZZO = "https://covers.librarything.com/devkey/%s/large/isbn/%s";

    @Override
    public String nome() {
        return "LibraryThing";
    }

    @Override
    public boolean attiva() {
        return !Chiavi.LIBRARY_THING.isEmpty();
    }

    @Override
    public byte[] copertina(String isbn) {
        byte[] immagine = Rete.byteDi(String.format(INDIRIZZO, Chiavi.LIBRARY_THING, isbn));
        return (immagine != null && immagine.length >= BYTE_MINIMI) ? immagine : null;
    }
}
