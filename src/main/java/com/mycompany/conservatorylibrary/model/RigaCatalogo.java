package com.mycompany.conservatorylibrary.model;

import java.util.ArrayList;
import java.util.List;

// Riga del foglio excell
public class RigaCatalogo {

    private final long id;
    private final String titolo;
    private final String autori;
    private final Integer anno;
    private final Integer pagine;
    private final String editore;
    private final String citta;
    private final String lingua;
    private final String isbn;
    private final String categoria;

    private final List<String> tag;
    private final List<String> sh;

    private final String ebp;
    private final String livello;
    private final String tipologia;
    private final String collocazione;
    private final String note;
    private final String riassunto;
    private final String indice;
    private final String link;

    public RigaCatalogo(long id, String titolo, String autori, Integer anno, Integer pagine,
            String editore, String citta, String lingua, String isbn,
            String categoria, List<String> tag, List<String> sh,
            String ebp, String livello, String tipologia, String collocazione,
            String note, String riassunto, String indice, String link) {
        this.id = id;
        this.titolo = titolo;
        this.autori = autori;
        this.anno = anno;
        this.pagine = pagine;
        this.editore = editore;
        this.citta = citta;
        this.lingua = lingua;
        this.isbn = isbn;
        this.categoria = categoria;
        this.tag = (tag == null) ? new ArrayList<>() : tag;
        this.sh = (sh == null) ? new ArrayList<>() : sh;
        this.ebp = ebp;
        this.livello = livello;
        this.tipologia = tipologia;
        this.collocazione = collocazione;
        this.note = note;
        this.riassunto = riassunto;
        this.indice = indice;
        this.link = link;
    }

    public long getId() {
        return id;
    }

    public String getTitolo() {
        return titolo;
    }

    public String getAutori() {
        return autori;
    }

    public Integer getAnno() {
        return anno;
    }

    public Integer getPagine() {
        return pagine;
    }

    public String getEditore() {
        return editore;
    }

    public String getCitta() {
        return citta;
    }

    public String getLingua() {
        return lingua;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getCategoria() {
        return categoria;
    }

    public List<String> getTag() {
        return tag;
    }

    public List<String> getSh() {
        return sh;
    }

    public String getEbp() {
        return ebp;
    }

    public String getLivello() {
        return livello;
    }

    public String getTipologia() {
        return tipologia;
    }

    public String getCollocazione() {
        return collocazione;
    }

    public String getNote() {
        return note;
    }

    public String getRiassunto() {
        return riassunto;
    }

    public String getIndice() {
        return indice;
    }

    public String getLink() {
        return link;
    }

    public static String voce(List<String> elenco, int n, int quante) {

        if (elenco == null || n >= elenco.size()) {
            return "";
        }
        if (n < quante - 1) {
            return elenco.get(n);
        }
        return String.join("; ", elenco.subList(n, elenco.size()));
    }
}
