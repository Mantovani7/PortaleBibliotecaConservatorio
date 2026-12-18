package com.mycompany.conservatorylibrary.model;

import java.util.ArrayList;
import java.util.List;

public class NuovoDocumento {

    // Il documento che si sta modificando, 0 quando è nuovo

    private long id;

    private String isbn;

    private String titolo;
    private Integer anno;
    private String lingua;
    private Integer pagine;
    private Livello livello;
    private String link;
    private String riassunto;
    private String indice;
    private String note;
    private Ebp ebp;
    private long tipologiaId;
    private long categoriaId;

    private final List<Parola> tag = new ArrayList<>();
    private final List<Soggetto> sh = new ArrayList<>();

    private long editoreId;
    private String editoreNuovo;
    private long editoreCitta;

    private final List<Contributo> contributi = new ArrayList<>();
    private final List<Copia> copie = new ArrayList<>();

    /*
      Si indica chi ha lavorato al documento
      Il ruolo sta qui e non dentro Person perchè vale solo dentro questo documento
     */
    public static final class Contributo {

        // 0 quando la persona nasce adesso
        private final long personaId;

        private final String nome;
        private final String cognome;
        private final Ruolo ruolo;

        public Contributo(long personaId, Ruolo ruolo) {
            this(personaId, null, null, ruolo);
        }

        public Contributo(String nome, String cognome, Ruolo ruolo) {
            this(0, nome, cognome, ruolo);
        }

        private Contributo(long personaId, String nome, String cognome, Ruolo ruolo) {
            this.personaId = personaId;
            this.nome = nome;
            this.cognome = cognome;
            this.ruolo = ruolo;
        }

        public long getPersonaId() {
            return personaId;
        }

        public String getNome() {
            return nome;
        }

        public String getCognome() {
            return cognome;
        }

        public Ruolo getRuolo() {
            return ruolo;
        }

        public boolean daCreare() {
            return personaId <= 0;
        }

        public boolean valido() {
            return ruolo != null
                && (personaId > 0 || (pieno(nome) && pieno(cognome)));
        }

        private static boolean pieno(String s) {
            return s != null && !s.isBlank();
        }
    }

    // Controllo se mancano campi
    public String cosaManca() {
        if (isbn == null || isbn.isBlank()) {
            return "l’ISBN";
        }
        if (titolo == null || titolo.isBlank()) {
            return "il titolo";
        }
        
        if (lingua == null || lingua.isBlank()) {
            return "la lingua";
        }
        if (pagine == null || pagine <= 0) {
            return "il numero di pagine";
        }
        if (tipologiaId <= 0) {
            return "la tipologia";
        }

        if (copie.isEmpty()) {
            return "almeno una copia";
        }
        for (int i = 0; i < copie.size(); i++) {
            if (copie.get(i).isSenzaPosto()) {
                return "la collocazione della copia " + (i + 1);
            }
        }
        return null;
    }

    // Get e Set
    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitolo() {
        return titolo;
    }

    public void setTitolo(String titolo) {
        this.titolo = titolo;
    }

    public Integer getAnno() {
        return anno;
    }

    public void setAnno(Integer anno) {
        this.anno = anno;
    }

    public String getLingua() {
        return lingua;
    }

    public void setLingua(String lingua) {
        this.lingua = lingua;
    }

    public Integer getPagine() {
        return pagine;
    }

    public void setPagine(Integer pagine) {
        this.pagine = pagine;
    }

    public Livello getLivello() {
        return livello;
    }

    public void setLivello(Livello livello) {
        this.livello = livello;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getRiassunto() {
        return riassunto;
    }

    public void setRiassunto(String riassunto) {
        this.riassunto = riassunto;
    }

    public String getIndice() {
        return indice;
    }

    public void setIndice(String indice) {
        this.indice = indice;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Ebp getEbp() {
        return ebp;
    }

    public void setEbp(Ebp ebp) {
        this.ebp = ebp;
    }

    public long getTipologiaId() {
        return tipologiaId;
    }

    public void setTipologiaId(long tipologiaId) {
        this.tipologiaId = tipologiaId;
    }

    public List<Parola> getTag() {
        return tag;
    }

    public List<Soggetto> getSh() {
        return sh;
    }

    public long getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(long categoriaId) {
        this.categoriaId = categoriaId;
    }

    public long getEditoreId() {
        return editoreId;
    }

    public void setEditoreId(long editoreId) {
        this.editoreId = editoreId;
    }

    public String getEditoreNuovo() {
        return editoreNuovo;
    }

    public void setEditoreNuovo(String editoreNuovo) {
        this.editoreNuovo = editoreNuovo;
    }

    public long getEditoreCitta() {
        return editoreCitta;
    }

    public void setEditoreCitta(long editoreCitta) {
        this.editoreCitta = editoreCitta;
    }

    // Restituisce true quando l'editore va prima creato
    public boolean editoreDaCreare() {
        return editoreNuovo != null && !editoreNuovo.isBlank();
    }

    public List<Contributo> getContributi() {
        return contributi;
    }

    public List<Copia> getCopie() {
        return copie;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public boolean esiste() {
        return id > 0;
    }

    public static final class Parola {

        private final long id;
        private final String nome;

        public Parola(long id) {
            this.id = id;
            this.nome = null;
        }
        
        public Parola(String nome) {
            this.id = 0;
            this.nome = nome;
        }

        public long getId() {
            return id;
        }

        public String getNome() {
            return nome;
        }

        public boolean daCreare() {
            return id <= 0 && nome != null && !nome.isBlank();
        }

        public boolean valido() {
            return id > 0 || daCreare();
        }
    }
    
    public static final class Soggetto {

        private final long id;
        private final String intestazione;

        public Soggetto(long id) {
            this.id = id;
            this.intestazione = null;
        }

        public Soggetto(String intestazione) {
            this.id = 0;
            this.intestazione = intestazione;
        }

        public long getId() {
            return id;
        }

        public String getIntestazione() {
            return intestazione;
        }

        public boolean daCreare() {
            return id <= 0 && intestazione != null && !intestazione.isBlank();
        }

        public boolean valido() {
            return id > 0 || daCreare();
        }
    }
}
