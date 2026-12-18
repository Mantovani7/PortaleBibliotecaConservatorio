package com.mycompany.conservatorylibrary.model;

public class User extends Person{
    
    Role ruolo;
    boolean nuovo;

    public User(long id, String nome, String cognome, Role ruolo){
        this(id, nome, cognome, ruolo, false);
    }

    public User(long id, String nome, String cognome, Role ruolo, boolean nuovo){
        super(id, nome, cognome);
        this.ruolo = ruolo;
        this.nuovo = nuovo;
    }

    public boolean isNuovo() {
        return nuovo;
    }

    public void setNuovo(boolean nuovo) {
        this.nuovo = nuovo;
    }

    public Role getRuolo() {
        return ruolo;
    }

    public void setRuolo(Role ruolo) {
        this.ruolo = ruolo;
    }
    
    
}
