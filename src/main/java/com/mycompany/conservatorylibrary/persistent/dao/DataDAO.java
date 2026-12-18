package com.mycompany.conservatorylibrary.persistent.dao;

import com.mycompany.conservatorylibrary.model.Categoria;
import com.mycompany.conservatorylibrary.model.Citta;
import com.mycompany.conservatorylibrary.model.Editore;
import com.mycompany.conservatorylibrary.model.Sh;
import com.mycompany.conservatorylibrary.model.Tag;
import com.mycompany.conservatorylibrary.model.Tipologia;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public interface DataDAO {
    // Rifiuto da parte del db
    long ERRORE = -1;
    
    public ArrayList<Categoria> getCategoria();
    public Map<Tipologia, Long> getNumberOfType();
    public ArrayList<Tag> getTag();

    // Il vocabolario degli sh, in ordine alfabetico
    public ArrayList<Sh> getSh();

    // Gli editori con quanti documenti hanno
    public Map<Editore, Long> getEditori();

    // Le città con quanti editori ci hanno la sede
    public Map<Citta, Long> getCitta();

    // Inserimento delle voci di vocabolario
    public long addTag(String nome);
    public long addCategoria(String nome);
    public long addTipologia(String nome);
    
    // Inserimento Editore
    public long addEditore(String nome, List<Long> citta);

    // Il nome viene messo in maiuscolo prima di scriverlo
    public long addCitta(String nome);

    // Restituisce un editore
    public Editore getEditore(long id);

    // Aggiornamento di un editore
    public boolean aggiornaEditore(long id, String nome, List<Long> citta);

    // Controllo di editori con un nome simile
    public ArrayList<Editore> similiEditore(String nome);

    // Eliminazione. Una voce usata da almeno un documento non si elimina
    public long removeTag(long id);
    public long removeCategoria(long id);
    public long removeTipologia(long id);
    public long removeEditore(long id);
    public long removeCitta(long id);
}
