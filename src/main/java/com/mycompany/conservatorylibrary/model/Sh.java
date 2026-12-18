package com.mycompany.conservatorylibrary.model;

public class Sh {

    private long id;
    private String intestazione;

    public Sh(long id, String intestazione) {
        this.id = id;
        this.intestazione = intestazione;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getIntestazione() {
        return intestazione;
    }

    public void setIntestazione(String intestazione) {
        this.intestazione = intestazione;
    }
}
