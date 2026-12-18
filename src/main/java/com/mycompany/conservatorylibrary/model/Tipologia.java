package com.mycompany.conservatorylibrary.model;

public class Tipologia {
    
    private long id;
    private String nome;

    public Tipologia(long id, String nome) {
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
        if (this == o) return true;
        if (!(o instanceof Tipologia))
            return false;
        return id == ((Tipologia) o).id;
    }

    @Override
    public int hashCode() { 
        return Long.hashCode(id); 
    }
    
}
