package com.mycompany.conservatorylibrary.persistent.dao;

import com.mycompany.conservatorylibrary.model.Contributore;
import java.util.ArrayList;

public interface PersonaDAO {

    // I contributori, in ordine di cognome
    ArrayList<Contributore> elenco();

    // Le persone già in archivio che si chiamano quasi così
    ArrayList<Contributore> simili(String nome, String cognome);

    // Ritorna l'id della nuova persona
    long aggiungi(String nome, String cognome);

    // Toglie una persona
    long elimina(long id);

    // Il codice che elimina() restituisce quando la persona ha un account
    long HA_ACCOUNT = -2;
}
