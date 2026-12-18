package com.mycompany.conservatorylibrary.api;

import java.util.ArrayList;
import java.util.List;

public class Scheda {

    private String titolo;
    private Integer anno;
    private Integer pagine;
    private String lingua;
    private String editore;
    private String riassunto;
    private String indice;
    private String link;
    private final List<String> autori = new ArrayList<>();
    private String fonte;

    public boolean vuota() {
        return titolo == null && anno == null && pagine == null
                && riassunto == null && indice == null && editore == null
                && autori.isEmpty();
    }

    public void completaCon(Scheda altra) {
        if (altra == null || altra.vuota()) {
            return;
        }
        boolean servita = false;

        if (titolo == null) {
            titolo = altra.titolo;
            servita |= titolo != null;
        }
        if (anno == null) {
            anno = altra.anno;
            servita |= anno != null;
        }
        if (pagine == null) {
            pagine = altra.pagine;
            servita |= pagine != null;
        }
        if (lingua == null) {
            lingua = altra.lingua;
            servita |= lingua != null;
        }
        if (editore == null) {
            editore = altra.editore;
            servita |= editore != null;
        }
        if (riassunto == null) {
            riassunto = altra.riassunto;
            servita |= riassunto != null;
        }
        if (indice == null) {
            indice = altra.indice;
            servita |= indice != null;
        }
        if (link == null) {
            link = altra.link;
            servita |= link != null;
        }

        if (autori.isEmpty() && !altra.autori.isEmpty()) {
            autori.addAll(altra.autori);
            servita = true;
        }

        if (servita && altra.fonte != null) {
            fonte = (fonte == null) ? altra.fonte : fonte + " · " + altra.fonte;
        }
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

    public Integer getPagine() {
        return pagine;
    }

    public void setPagine(Integer pagine) {
        this.pagine = pagine;
    }

    public String getLingua() {
        return lingua;
    }

    public void setLingua(String lingua) {
        this.lingua = lingua;
    }

    public String getEditore() {
        return editore;
    }

    public void setEditore(String editore) {
        this.editore = editore;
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

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public List<String> getAutori() {
        return autori;
    }

    public String getFonte() {
        return fonte;
    }

    public void setFonte(String fonte) {
        this.fonte = fonte;
    }
}
