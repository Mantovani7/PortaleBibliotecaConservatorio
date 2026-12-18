package com.mycompany.conservatorylibrary.search.user;

import com.mycompany.conservatorylibrary.model.Categoria;
import com.mycompany.conservatorylibrary.model.Documento;
import com.mycompany.conservatorylibrary.model.Sh;
import com.mycompany.conservatorylibrary.model.Tag;
import com.mycompany.conservatorylibrary.model.Tipologia;
import com.mycompany.conservatorylibrary.persistent.dao.SearchDAO;
import com.mycompany.conservatorylibrary.web.AbstractPortalServlet;
import com.mycompany.conservatorylibrary.web.util.Attributi;
import com.mycompany.conservatorylibrary.web.util.Filtri;
import com.mycompany.conservatorylibrary.web.util.Pages;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SearchServlet extends AbstractPortalServlet {

    private static final int PER_PAGINA = 20;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        SearchDAO searchDAO = factoryDAO.getSearchDAO();

        // I filtri li legge Filtri
        Filtri filtri = Filtri.leggi(request);

        String testo = filtri.getTesto();
        List<Long> tipologie = filtri.getTipologie();
        List<Long> categorie = filtri.getCategorie();
        long tag = filtri.getTag();
        long sh = filtri.getSh();
        Integer annoDa = filtri.getAnnoDa();
        Integer annoA = filtri.getAnnoA();
        String ordine = filtri.getOrdine();

        // Conteggio delle pagine
        long totale = searchDAO.conta(testo, tipologie, categorie, tag, sh, annoDa, annoA);

        int pagine = (totale == 0) ? 1 : (int) Math.ceil(totale / (double) PER_PAGINA);
        int pagina = (int) Filtri.idOppureZero(request, Attributi.PAGINA);
        if (pagina < 1) {
            pagina = 1;
        }
        if (pagina > pagine) {
            pagina = pagine;
        }

        // Presa dei risultati
        ArrayList<Documento> risultati = searchDAO.cerca(testo, tipologie, categorie, tag, sh,
                annoDa, annoA, ordine,
                pagina, PER_PAGINA);

        // Creazione degli attributi
        request.setAttribute(Attributi.RISULTATI, risultati);
        request.setAttribute(Attributi.TOTALE, totale);
        request.setAttribute(Attributi.PAGINA, pagina);
        request.setAttribute(Attributi.PAGINE, pagine);
        request.setAttribute(Attributi.TITOLO_PAGINA,
                titolo(testo, tipologie, categorie, tag, sh));

        // unica uscita: dopo il forward la risposta e' chiusa
        requestRedirect(request, response, Pages.RISULTATI);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }

    // Titolo della pagina
    private String titolo(String testo, List<Long> tipologie, List<Long> categorie,
                          long tag, long sh) {
        if (testo != null && !testo.isBlank()) {
            return "Risultati per \"" + testo.trim() + "\"";
        }
        if (tag > 0) {
            return nomeTag(tag);
        }
        if (sh > 0) {
            return nomeSh(sh);
        }
        if (categorie.size() == 1) {
            return nomeCategoria(categorie.get(0));
        }
        if (tipologie.size() == 1) {
            return nomeTipologia(tipologie.get(0));
        }
        return "Tutto l'archivio";
    }

    @SuppressWarnings("unchecked")
    private String nomeCategoria(long id) {
        Object o = getServletContext().getAttribute(Attributi.CATEGORIE);
        if (o instanceof List) {
            for (Categoria c : (List<Categoria>) o) {
                if (c.getId() == id) {
                    return c.getNome();
                }
            }
        }
        return "Categoria";
    }

    @SuppressWarnings("unchecked")
    private String nomeTag(long id) {
        Object o = getServletContext().getAttribute(Attributi.TAG);
        if (o instanceof List) {
            for (Tag t : (List<Tag>) o) {
                if (t.getId() == id) {
                    return t.getNome();
                }
            }
        }
        return "Parola chiave";
    }

    @SuppressWarnings("unchecked")
    private String nomeSh(long id) {
        Object o = getServletContext().getAttribute(Attributi.SH);
        if (o instanceof List) {
            for (Sh s : (List<Sh>) o) {
                if (s.getId() == id) {
                    return s.getIntestazione();
                }
            }
        }
        return "Soggettario";
    }

    @SuppressWarnings("unchecked")
    private String nomeTipologia(long id) {
        Object o = getServletContext().getAttribute(Attributi.TIPOLOGIE);
        if (o instanceof Map) {
            for (Tipologia t : ((Map<Tipologia, Long>) o).keySet()) {
                if (t.getId() == id) {
                    return t.getNome();
                }
            }
        }
        return "Tipologia";
    }
}
