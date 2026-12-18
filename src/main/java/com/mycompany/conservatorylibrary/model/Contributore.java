package com.mycompany.conservatorylibrary.model;

public class Contributore extends Person {
    
    private Ruolo ruolo;
    private long documenti;
    private boolean account;

    public Contributore(long id, String nome, String cognome) {
        super(id, nome, cognome);
    }

    public Ruolo getRuolo() {
        return ruolo;
    }

    public void setRuolo(Ruolo ruolo) {
        this.ruolo = ruolo;
    }

    public long getDocumenti() {
        return documenti;
    }

    public void setDocumenti(long documenti) {
        this.documenti = documenti;
    }

    public boolean isAccount() {
        return account;
    }

    public void setAccount(boolean account) {
        this.account = account;
    }
}
