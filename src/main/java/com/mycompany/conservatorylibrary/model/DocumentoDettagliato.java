package com.mycompany.conservatorylibrary.model;

import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashMap;

public class DocumentoDettagliato extends Documento {

    private String isbn;
    private URL url;
    private int pagine;
    private String riassunto;
    private String indice;
    private Livello livello;
    private boolean disponibile;

    private ArrayList<Categoria> categoria;
    private ArrayList<Tag> tag;
    private ArrayList<Sh> sh;
    private LinkedHashMap<String, ArrayList<Person>> contributi;

    // le copie con la loro collocazione: le vedono solo i bibliotecari
    private ArrayList<Copia> copie;

    // visualizzabile solo dai bibliotecari
    private String note;

    public DocumentoDettagliato() {
        super();
        categoria = new ArrayList<>();
        tag = new ArrayList<>();
        sh = new ArrayList<>();
        contributi = new LinkedHashMap<>();
        copie = new ArrayList<>();
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public URL getUrl() {
        return url;
    }

    public void setUrl(URL url) {
        this.url = url;
    }

    public int getPagine() {
        return pagine;
    }

    public void setPagine(int pagine) {
        this.pagine = pagine;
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

    public boolean isDisponibile() {
        return disponibile;
    }

    public void setDisponibile(boolean disponibile) {
        this.disponibile = disponibile;
    }

    public LinkedHashMap<String, ArrayList<Person>> getContributi() {
        return contributi;
    }

    public void setContributi(LinkedHashMap<String, ArrayList<Person>> contributi) {
        this.contributi = contributi;
    }

    public void addContributo(String ruolo, Person persona) {
        contributi.computeIfAbsent(ruolo, r -> new ArrayList<>()).add(persona);
        addContribuente(persona);
    }

    public Livello getLivello() {
        return livello;
    }

    public void setLivello(Livello livello) {
        this.livello = livello;
    }

    public ArrayList<Categoria> getCategoria() {
        return categoria;
    }

    public void setCategoria(ArrayList<Categoria> categoria) {
        this.categoria = categoria;
    }

    public ArrayList<Tag> getTag() {
        return tag;
    }

    public void setTag(ArrayList<Tag> tag) {
        this.tag = tag;
    }

    public ArrayList<Sh> getSh() {
        return sh;
    }

    public void setSh(ArrayList<Sh> sh) {
        this.sh = sh;
    }

    public ArrayList<Copia> getCopie() {
        return copie;
    }

    public void setCopie(ArrayList<Copia> copie) {
        this.copie = copie;
    }

    public int getQuanteCopie() {
        return copie.size();
    }

    public int getQuanteDisponibili() {
        int n = 0;
        for (Copia copia : copie) {
            if (copia.isDisponibile()) {
                n++;
            }
        }
        return n;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

}
