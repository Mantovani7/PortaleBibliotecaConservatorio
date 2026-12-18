package com.mycompany.conservatorylibrary.search.user;

import com.mycompany.conservatorylibrary.model.RigaCatalogo;
import com.mycompany.conservatorylibrary.web.AbstractPortalServlet;
import com.mycompany.conservatorylibrary.web.util.Csv;
import com.mycompany.conservatorylibrary.web.util.Filtri;
import com.mycompany.conservatorylibrary.web.util.Sessione;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// L'esportazione dei risultati in CSV,  /esporta
public class EsportaServlet extends AbstractPortalServlet {

    // Intestazione
    private static final List<String> INTESTAZIONI = Arrays.asList(
            "N.", "Titolo", "Autore / Curatore", "Anno", "N. pagine",
            "Editore", "Città editore", "Lingua testo", "ISBN",
            "Categoria", "Tag 1", "Tag 2", "Tag 3", "Tag 4",
            "SH 1", "SH 2", "SH 3", "SH 4",
            "EBP", "Livello", "Tipologia", "Collocazione", "Note",
            "Abstract", "Indice", "Link catalogo CBV");

    private static final int COLONNE_TAG = 4;
    private static final int COLONNE_SH = 4;
    private static final int RIGHE = 5000;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Filtri filtri = Filtri.leggi(request);

        ArrayList<RigaCatalogo> righe = factoryDAO.getSearchDAO().esporta(
                filtri.getTesto(), filtri.getTipologie(), filtri.getCategorie(),
                filtri.getTag(), filtri.getSh(), filtri.getAnnoDa(), filtri.getAnnoA(),
                filtri.getOrdine(), RIGHE);

        boolean interno = Sessione.utente(request) != null;

        prepara(response);

        try (PrintWriter uscita = response.getWriter()) {

            Csv csv = new Csv(uscita);
            csv.riga(INTESTAZIONI);

            int n = 0;
            for (RigaCatalogo riga : righe) {
                csv.riga(celle(riga, ++n, interno));
            }
        }
    }

    private static void prepara(HttpServletResponse response) {

        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"fondo-musicoterapia-" + LocalDate.now() + ".csv\"");
        response.setHeader("Cache-Control", "no-store");
    }

    // Costruzione per riga
    private static List<String> celle(RigaCatalogo riga, int n, boolean interno) {

        List<String> c = new ArrayList<>(INTESTAZIONI.size());

        c.add(String.valueOf(n));
        c.add(Csv.testo(riga.getTitolo()));
        c.add(Csv.testo(riga.getAutori()));
        c.add(Csv.numero(riga.getAnno()));
        c.add(Csv.numero(riga.getPagine()));
        c.add(Csv.testo(riga.getEditore()));
        c.add(Csv.testo(riga.getCitta()));
        c.add(Csv.testo(riga.getLingua()));
        c.add(Csv.testo(riga.getIsbn()));
        c.add(Csv.testo(riga.getCategoria()));

        for (int i = 0; i < COLONNE_TAG; i++) {
            c.add(RigaCatalogo.voce(riga.getTag(), i, COLONNE_TAG));
        }
        for (int i = 0; i < COLONNE_SH; i++) {
            c.add(RigaCatalogo.voce(riga.getSh(), i, COLONNE_SH));
        }

        c.add(Csv.testo(riga.getEbp()));
        c.add(Csv.testo(riga.getLivello()));
        c.add(Csv.testo(riga.getTipologia()));
        c.add(Csv.testo(riga.getCollocazione()));
        c.add(interno ? Csv.testo(riga.getNote()) : "");
        c.add(Csv.testo(riga.getRiassunto()));
        c.add(Csv.testo(riga.getIndice()));
        c.add(Csv.testo(riga.getLink()));

        return c;
    }
}
