package com.mycompany.conservatorylibrary.model;

import java.util.ArrayList;
import java.util.List;

public class Editore {

    private final long id;
    private final String nome;
    private final List<Citta> citta = new ArrayList<>();

    public Editore(long id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public List<Citta> getCitta() {
        return citta;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Editore)) {
            return false;
        }
        return id == ((Editore) o).id;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }
}
