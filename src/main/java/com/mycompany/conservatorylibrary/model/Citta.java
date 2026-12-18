package com.mycompany.conservatorylibrary.model;

public class Citta {

    private final long id;
    private final String nome;

    public Citta(long id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Citta)) {
            return false;
        }
        return id == ((Citta) o).id;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }
}
