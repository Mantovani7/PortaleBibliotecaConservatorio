package com.mycompany.conservatorylibrary.persistent.dao;

import com.mycompany.conservatorylibrary.model.Documento;
import com.mycompany.conservatorylibrary.model.RigaCatalogo;
import java.util.ArrayList;
import java.util.List;

public interface SearchDAO {

    ArrayList<Documento> cerca(String testo, List<Long> tipologie, List<Long> categorie,
                               long tag, long sh, Integer annoDa, Integer annoA,
                               String ordine, int pagina, int perPagina);

    long conta(String testo, List<Long> tipologie, List<Long> categorie,
               long tag, long sh, Integer annoDa, Integer annoA);

    // Gli stessi documenti di cerca(), ma tutti e con tutto quello che va nel foglio di calcolo del fondo
    ArrayList<RigaCatalogo> esporta(String testo, List<Long> tipologie, List<Long> categorie,
                                    long tag, long sh, Integer annoDa, Integer annoA,
                                    String ordine, int quante);
}
