package com.mycompany.conservatorylibrary.model;

import java.util.ArrayList;

public class Documento {
    
    private long id;
    private String titolo;
    private Integer anno;
    private Ebp ebp;
    private String editore;
    private ArrayList<String> lingua = new ArrayList<>();
    private ArrayList<Person> contribuenti = new ArrayList<>();
    private Tipologia tipologia;
    
    public Documento(){
    }

    public Documento(long id, String titolo, Integer anno, Ebp ebp, String editore, ArrayList<String> lingua, ArrayList<Person> contribuenti, Tipologia tipologia) {
        this.id = id;
        this.titolo = titolo;
        this.anno = anno;
        this.ebp = ebp;
        this.editore = editore;
        this.lingua = lingua;
        this.contribuenti = contribuenti;
        this.tipologia = tipologia;
    }
    
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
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

    public Ebp getEbp() {
        return ebp;
    }

    public void setEbp(Ebp ebp) {
        this.ebp = ebp;
    }

    public String getEditore() {
        return editore;
    }

    public void setEditore(String editore) {
        this.editore = editore;
    }

    public ArrayList<String> getLingua() {
        return lingua;
    }

    public void setLingua(ArrayList<String> lingua) {
        this.lingua = lingua;
    }
    
    public void addLingua(String lingua){
        this.lingua.add(lingua);
    }

    public ArrayList<Person> getContribuenti() {
        return contribuenti;
    }

    public void setContribuenti(ArrayList<Person> contribuenti) {
        this.contribuenti = contribuenti;
    }
    
    public void addContribuente(Person persona){
        this.contribuenti.add(persona);
    }
    

    public Tipologia getTipologia() {
        return tipologia;
    }

    public void setTipologia(Tipologia tipologia) {
        this.tipologia = tipologia;
    }
}
