package com.mycompany.conservatorylibrary.web.util;

import com.mycompany.conservatorylibrary.api.FonteCopertine;
import com.mycompany.conservatorylibrary.api.GoogleBooks;
import com.mycompany.conservatorylibrary.api.LibraryThing;
import com.mycompany.conservatorylibrary.api.OpenLibrary;
import com.mycompany.conservatorylibrary.model.DocumentoDettagliato;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public final class Copertine {

    private Copertine() {
    }

    private static final Path CARTELLA = Path.of(System.getProperty("user.home"), "conservatory-copertine");

    // lista ordinata presso gli enti per ricercare la copertina
    // OpenLibrary nessuna key
    // GoogleBook più completa
    // LibraryThing complementare
    private static final List<FonteCopertine> FONTI = List.of(new OpenLibrary(), new GoogleBooks(), new LibraryThing());

    private static final int ATTESA_MASSIMA = 6;

    // Memoria di ricerca delle copertine non presenti in nessuna fonte, si resetta all'avvio dell'applicazione
    private static final Set<String> SENZA_COPERTINA = ConcurrentHashMap.newKeySet();

    // Scaricamenti in corso, se ci sono più scaricamenti uguali devono essere unificati
    private static final Map<String, Future<?>> IN_CORSO = new ConcurrentHashMap<>();

    // Thread che mette in fila le chiamate, in modo da compattare le richieste delle copertine di una pagina
    private static final ExecutorService CODA = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "copertine");
        t.setDaemon(true);
        return t;
    });

    // indirizzo della pagina
    public static String indirizzo(DocumentoDettagliato documento) {

        if (documento == null) {
            return ripiego(0);
        }

        String isbn = FonteCopertine.soloCifre(documento.getIsbn());
        long tipologia = (documento.getTipologia() == null) ? 0 : documento.getTipologia().getId();

        if (isbn.length() != 10 && isbn.length() != 13) {
            return ripiego(tipologia);   // tesi, riviste, tutto cio' che non ha ISBN
        }
        return "/copertina?isbn=" + isbn + "&t=" + tipologia;
    }

    // Copertina di una tipologia di documento
    public static String ripiego(long tipologia) {
        return "/img/copertine/" + tipologia + ".png";
    }

    // Copertina generica
    public static String ripiegoGenerico() {
        return "/img/copertine/0.png";
    }

    // Se non c'è la copertina la scarica
    public static Path procura(String isbn) {

        Path file = file(isbn);
        if (Files.isReadable(file)) {
            return file;
        }
        if (SENZA_COPERTINA.contains(isbn)) {
            return null;
        }

        // Se c'è un'altra richiesta sullo stesso ISBN si attende lei
        Future<?> lavoro = IN_CORSO.computeIfAbsent(isbn, i -> CODA.submit(() -> cerca(i)));

        try {
            lavoro.get(ATTESA_MASSIMA, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } catch (Exception e) {
            return null;
        }

        return Files.isReadable(file) ? file : null;
    }

    private static Path file(String isbn) {
        return CARTELLA.resolve(isbn + ".jpg");
    }

    // Prova le fonti e si ferma alla prima corrispondenza
    private static void cerca(String isbn) {
        try {
            for (FonteCopertine fonte : FONTI) {
                if (fonte.attiva()) {
                    byte[] immagine = fonte.copertina(isbn);
                    if (immagine != null) {
                        salva(isbn, immagine);
                        return;
                    }
                }
            }
            SENZA_COPERTINA.add(isbn);

        } finally {
            IN_CORSO.remove(isbn);
            // Pausa fra una richiesta e l'altra, è il vincolo di LibraryThing
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private static void salva(String isbn, byte[] immagine) {
        try {
            Files.createDirectories(CARTELLA);
            Files.write(file(isbn), immagine);
        } catch (Exception e) {
            // Non si è trovata la copertina
            SENZA_COPERTINA.add(isbn);
        }
    }

    public static void chiudi() {
        CODA.shutdownNow();
        try {
            CODA.awaitTermination(2, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
