package com.mycompany.conservatorylibrary.api;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Cataloghi {

    private Cataloghi() {
    }

    private static final String GOOGLE = "https://www.googleapis.com/books/v1/volumes?q=isbn:%s&country=IT";
    private static final String OPEN_LIBRARY = "https://openlibrary.org/isbn/%s.json";
    private static final String AUTORE = "https://openlibrary.org/authors/%s.json";
    private static final String OPERA = "https://openlibrary.org%s.json";
    private static final int AUTORI_MASSIMI = 4;

    public static Scheda cerca(String isbn) {

        String pulito = FonteCopertine.soloCifre(isbn);
        if (pulito.length() < 10) {
            return null;
        }

        Scheda scheda = daGoogle(pulito);
        if (scheda == null) {
            scheda = new Scheda();
        }
        scheda.completaCon(daOpenLibrary(pulito));

        return scheda.vuota() ? null : scheda;
    }

    private static Scheda daGoogle(String isbn) {

        String indirizzo = String.format(GOOGLE, isbn);
        if (!Chiavi.GOOGLE_BOOKS.isEmpty()) {
            indirizzo = indirizzo + "&key=" + Chiavi.GOOGLE_BOOKS;
        }

        String risposta = Rete.testoDi(indirizzo);
        if (risposta == null || !risposta.contains("\"volumeInfo\"")) {
            return null;
        }

        String info = dopo(risposta, "\"volumeInfo\"");

        Scheda s = new Scheda();
        s.setFonte("Google Books");
        s.setTitolo(testo(info, "title"));
        s.setAnno(anno(testo(info, "publishedDate")));
        s.setPagine(numero(info, "pageCount"));
        s.setLingua(lingua(testo(info, "language")));
        s.setEditore(testo(info, "publisher"));
        s.setRiassunto(testo(info, "description"));
        s.setLink(testo(info, "infoLink"));
        s.getAutori().addAll(elenco(info, "authors"));

        return s.vuota() ? null : s;
    }

    private static Scheda daOpenLibrary(String isbn) {

        String risposta = Rete.testoDi(String.format(OPEN_LIBRARY, isbn));
        if (risposta == null) {
            return null;
        }

        Scheda s = new Scheda();
        s.setFonte("Open Library");
        s.setTitolo(testo(risposta, "title"));
        s.setAnno(anno(testo(risposta, "publish_date")));
        s.setPagine(numero(risposta, "number_of_pages"));
        s.setEditore(primoDellElenco(risposta, "publishers"));
        s.setIndice(indice(risposta));
        s.getAutori().addAll(autoriOpenLibrary(risposta));

        s.setRiassunto(descrizione(risposta));
        if (s.getRiassunto() == null) {
            s.setRiassunto(descrizione(operaDi(risposta)));
        }
        
        Matcher m = Pattern.compile("/languages/([a-z]{2,3})").matcher(risposta);
        if (m.find()) {
            s.setLingua(lingua(m.group(1)));
        }

        return s.vuota() ? null : s;
    }

    private static String operaDi(String edizione) {

        Matcher m = Pattern.compile("(/works/OL\\d+W)").matcher(edizione);
        if (!m.find()) {
            return null;
        }
        return Rete.testoDi(String.format(OPERA, m.group(1)));
    }

    private static String descrizione(String json) {

        if (json == null) {
            return null;
        }

        for (String campo : new String[]{"description", "first_sentence"}) {

            String diretta = testo(json, campo);
            if (diretta != null) {
                return diretta;
            }

            Matcher m = Pattern.compile(
                    "\"" + campo + "\"\\s*:\\s*\\{[^}]*?\"value\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"")
                    .matcher(json);
            if (m.find()) {
                String valore = ripulisci(m.group(1));
                if (!valore.isBlank()) {
                    return valore;
                }
            }
        }
        return null;
    }

    private static List<String> autoriOpenLibrary(String json) {

        List<String> nomi = new ArrayList<>();
        Matcher m = Pattern.compile("/authors/(OL\\d+A)").matcher(json);

        while (m.find() && nomi.size() < AUTORI_MASSIMI) {
            String pagina = Rete.testoDi(String.format(AUTORE, m.group(1)));
            String nome = testo(pagina, "name");
            if (nome != null && !nomi.contains(nome)) {
                nomi.add(nome);
            }
        }
        return nomi;
    }

    private static List<String> elenco(String json, String campo) {

        List<String> voci = new ArrayList<>();
        String dentro = dopo(json, "\"" + campo + "\"");
        if (dentro == null) {
            return voci;
        }
        int fine = dentro.indexOf(']');
        if (fine > 0) {
            dentro = dentro.substring(0, fine);
        }

        Matcher m = Pattern.compile("\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(dentro);
        while (m.find() && voci.size() < AUTORI_MASSIMI) {
            String voce = ripulisci(m.group(1));
            if (!voce.isBlank() && !voci.contains(voce)) {
                voci.add(voce);
            }
        }
        return voci;
    }

    private static String indice(String json) {

        String elenco = dopo(json, "\"table_of_contents\"");
        if (elenco == null) {
            return null;
        }
        
        int fine = elenco.indexOf(']');
        if (fine > 0) {
            elenco = elenco.substring(0, fine);
        }

        List<String> righe = new ArrayList<>();
        Matcher m = Pattern.compile("\"title\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(elenco);
        while (m.find()) {
            String riga = ripulisci(m.group(1));
            if (!riga.isBlank()) {
                righe.add(riga);
            }
        }
        return righe.isEmpty() ? null : String.join("\n", righe);
    }

    private static String testo(String json, String campo) {
        if (json == null) {
            return null;
        }
        Matcher m = Pattern.compile(
                "\"" + Pattern.quote(campo) + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(json);
        if (!m.find()) {
            return null;
        }
        String valore = ripulisci(m.group(1));
        return valore.isBlank() ? null : valore;
    }

    private static Integer numero(String json, String campo) {
        if (json == null) {
            return null;
        }
        Matcher m = Pattern.compile(
                "\"" + Pattern.quote(campo) + "\"\\s*:\\s*(\\d{1,6})").matcher(json);
        return m.find() ? Integer.valueOf(m.group(1)) : null;
    }

    private static String primoDellElenco(String json, String campo) {
        if (json == null) {
            return null;
        }
        Matcher m = Pattern.compile(
                "\"" + Pattern.quote(campo) + "\"\\s*:\\s*\\[\\s*\"((?:[^\"\\\\]|\\\\.)*)\"")
                .matcher(json);
        if (!m.find()) {
            return null;
        }
        String valore = ripulisci(m.group(1));
        return valore.isBlank() ? null : valore;
    }

    private static String dopo(String json, String campo) {
        if (json == null) {
            return null;
        }
        int da = json.indexOf(campo);
        return da < 0 ? null : json.substring(da + campo.length());
    }

    private static String ripulisci(String grezzo) {
        StringBuilder sb = new StringBuilder(grezzo.length());
        for (int i = 0; i < grezzo.length(); i++) {
            char c = grezzo.charAt(i);
            if (c != '\\' || i + 1 >= grezzo.length()) {
                sb.append(c);
                continue;
            }
            char dopo = grezzo.charAt(++i);
            switch (dopo) {
                case 'n' -> sb.append('\n');
                case 't' -> sb.append(' ');
                case 'r' -> {  }
                case 'u' -> {
                    if (i + 4 < grezzo.length()) {
                        try {
                            sb.append((char) Integer.parseInt(grezzo.substring(i + 1, i + 5), 16));
                            i += 4;
                        } catch (NumberFormatException e) {
                            sb.append(dopo);
                        }
                    }
                }
                default -> sb.append(dopo); 
            }
        }
        return sb.toString().trim();
    }

    private static Integer anno(String data) {
        if (data == null) {
            return null;
        }
        Matcher m = Pattern.compile("(1[0-9]{3}|20[0-9]{2})").matcher(data);
        return m.find() ? Integer.valueOf(m.group(1)) : null;
    }

    private static String lingua(String codice) {
        if (codice == null) {
            return null;
        }
        return switch (codice.trim().toLowerCase()) {
            case "it", "ita" -> "Italiano";
            case "en", "eng" -> "Inglese";
            case "fr", "fre", "fra" -> "Francese";
            case "de", "ger", "deu" ->"Tedesco";
            case "es", "spa" -> "Spagnolo";
            default -> null;
        };
    }
}
