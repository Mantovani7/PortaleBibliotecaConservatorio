package com.mycompany.conservatorylibrary.model;

public class Person {

    private long id;
    private String nome;
    private String cognome;

    public Person() {
    }

    public Person(long id, String nome, String cognome) {
        this.id = id;
        this.nome = nome;
        this.cognome = cognome;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCognome() {
        return cognome;
    }

    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    public String getEtichetta() {
        return cognome + ", " + nome;
    }
}
