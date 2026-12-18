package com.mycompany.conservatorylibrary.web.util;

import jakarta.servlet.ServletContext;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

/*
    Le icone devono essere dei PNG (controllo sui primi otto byte) (max: 10MB) (32x32 - 6kx6k risoluzione)
    Icone messe tutte nella cartella /img
*/
public final class Icone {

    private Icone() {
    }

    // Path risolto all'avvio dell'appcontextlistener
    private static volatile Path cartella;
    // Padri di risalita cercando al radice del progetto
    private static final int LIVELLI_RISALITA = 6;

    // Percorso dei sorgenti
    private static final String[] SORGENTI = {"src", "main", "webapp", "img"};

    // Si fissa la cartella delle immagini, richiama AppContextListener
    public static void inizializza(ServletContext contesto) {
        String reale = contesto.getRealPath("/img");
        Path distribuita = (reale == null) ? null : Path.of(reale);
        Path sorgente = sorgente(distribuita);
        cartella = (sorgente != null) ? sorgente : distribuita;
    }

    // Cartella img dei sorgenti, risalendo da quella scompattata
    private static Path sorgente(Path distribuita) {
        if (distribuita == null) {
            return null;
        }
        Path risalita = distribuita;
        for (int i = 0; i < LIVELLI_RISALITA; i++) {
            risalita = risalita.getParent();
            if (risalita == null) {
                return null;
            }
            Path candidata = risalita;
            for (String pezzo : SORGENTI) {
                candidata = candidata.resolve(pezzo);
            }
            if (Files.isDirectory(candidata)) {
                return candidata;
            }
        }
        return null;
    }

    // 10MB
    public static final long BYTE_MASSIMI = 10L * 1024L * 1024L;   // 10 MB
    // Lato dell'icona salvata
    private static final int LATO = 128;
    // Misura di accettazione
    private static final int LATO_MINIMO = 32;
    private static final int LATO_MASSIMO = 6000;

    // Firma del formato PNG
    private static final byte[] FIRMA_PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};

    public static Path file(long tipologia) {
        Path dove = cartella;
        return (dove == null) ? null : dove.resolve(tipologia + ".png");
    }

    // ritorna true se l'immagine ddella tipologia passata esiste
    public static boolean caricata(long tipologia) {
        Path file = file(tipologia);
        return file != null && Files.isReadable(file);
    }

    // L'indirizzo da mettere nel src, relativo al contesto
    public static String indirizzo(long tipologia) {
        return "/icona?t=" + tipologia;
    }

    // L'immagine generica
    public static String generica() {
        return "/img/0.png";
    }

    // Controlla e salva l'icona caricata
    public static boolean salva(long tipologia, InputStream contenuto) {
        try {
            byte[] originale = contenuto.readAllBytes();
            if (!isPng(originale)) {
                return false;
            }
            
            int[] misure = misure(originale);
            if (misure == null
                    || misure[0] < LATO_MINIMO || misure[1] < LATO_MINIMO
                    || misure[0] > LATO_MASSIMO || misure[1] > LATO_MASSIMO) {
                return false;
            }

            BufferedImage immagine = ImageIO.read(new ByteArrayInputStream(originale));
            if (immagine == null) {
                return false;
            }

            Path destinazione = file(tipologia);
            if (destinazione == null) {
                return false;
            }
            Files.createDirectories(destinazione.getParent());
            ImageIO.write(quadrata(immagine), "png", destinazione.toFile());
            return true;

        } catch (Exception e) {
            return false;
        }
    }

    // Eliminazione icona quando si elimina una tipologia
    public static void elimina(long tipologia) {
        try {
            Path file = file(tipologia);
            if (file != null) {
                Files.deleteIfExists(file);
            }
        } catch (Exception e) {
            // Resta un file orfano
        }
    }
    /**
     * Ritaglia al centro il lato corto e riduce a 128x128.
     *
     * Ritagliare e non schiacciare: deformare un'immagine per farla stare in
     * un quadrato si vede, togliere i bordi no.
     */
    private static BufferedImage quadrata(BufferedImage originale) {

        int lato = Math.min(originale.getWidth(), originale.getHeight());
        int x = (originale.getWidth() - lato) / 2;
        int y = (originale.getHeight() - lato) / 2;

        BufferedImage ritaglio = originale.getSubimage(x, y, lato, lato);

        // TYPE_INT_ARGB e non RGB: le icone hanno il fondo trasparente, e
        // senza il canale alfa diventerebbe nero.
        BufferedImage finale = new BufferedImage(LATO, LATO, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = finale.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                           RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        
        g.setRenderingHint(RenderingHints.KEY_RENDERING,
                           RenderingHints.VALUE_RENDER_QUALITY);
        
        g.drawImage(ritaglio, 0, 0, LATO, LATO, null);
        g.dispose();
        return finale;
    }

    private static int[] misure(byte[] immagine) {
        try (ImageInputStream flusso =
                     ImageIO.createImageInputStream(new ByteArrayInputStream(immagine))) {

            Iterator<ImageReader> lettori = ImageIO.getImageReaders(flusso);
            if (!lettori.hasNext()) {
                return null;
            }
            ImageReader lettore = lettori.next();
            try {
                lettore.setInput(flusso);
                return new int[]{lettore.getWidth(0), lettore.getHeight(0)};
            } finally {
                lettore.dispose();
            }

        } catch (Exception e) {
            return null;
        }
    }

    private static boolean isPng(byte[] immagine) {
        if (immagine == null || immagine.length < FIRMA_PNG.length) {
            return false;
        }
        for (int i = 0; i < FIRMA_PNG.length; i++) {
            if (immagine[i] != FIRMA_PNG[i]) {
                return false;
            }
        }
        return true;
    }
}
