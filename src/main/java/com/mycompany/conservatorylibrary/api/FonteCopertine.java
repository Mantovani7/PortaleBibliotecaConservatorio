package com.mycompany.conservatorylibrary.api;

public interface FonteCopertine {

    String nome();
    
    byte[] copertina(String isbn);

    default boolean attiva() {
        return true;
    }

    static String soloCifre(String isbn) {
        return isbn == null ? "" : isbn.replaceAll("[^0-9Xx]", "");
    }

    int BYTE_MINIMI = 1000;
}
