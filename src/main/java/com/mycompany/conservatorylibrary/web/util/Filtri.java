package com.mycompany.conservatorylibrary.web.util;

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

// I filtri di una ricerca
public final class Filtri {

    private final String testo;
    private final List<Long> tipologie;
    private final List<Long> categorie;
    private final long tag;
    private final long sh;
    private final Integer annoDa;
    private final Integer annoA;
    private final String ordine;

    private Filtri(String testo, List<Long> tipologie, List<Long> categorie, long tag, long sh, Integer annoDa, Integer annoA, String ordine) {
        this.testo = testo;
        this.tipologie = tipologie;
        this.categorie = categorie;
        this.tag = tag;
        this.sh = sh;
        this.annoDa = annoDa;
        this.annoA = annoA;
        this.ordine = ordine;
    }

    public static Filtri leggi(HttpServletRequest request) {
        return new Filtri(
                request.getParameter(Attributi.SEARCH_BAR),
                idValidi(request.getParameterValues(Attributi.TIPOLOGIE)),
                idValidi(request.getParameterValues(Attributi.CATEGORIE)),
                idOppureZero(request, Attributi.TAG),
                idOppureZero(request, Attributi.SH),
                anno(request, Attributi.ANNO_DA),
                anno(request, Attributi.ANNO_A),
                request.getParameter(Attributi.ORDINE));
    }

    public String getTesto() {
        return testo;
    }

    public List<Long> getTipologie() {
        return tipologie;
    }

    public List<Long> getCategorie() {
        return categorie;
    }

    public long getTag() {
        return tag;
    }

    public long getSh() {
        return sh;
    }

    public Integer getAnnoDa() {
        return annoDa;
    }

    public Integer getAnnoA() {
        return annoA;
    }

    public String getOrdine() {
        return ordine;
    }

    public static List<Long> idValidi(String[] valori) {
        List<Long> id = new ArrayList<>();
        if (valori == null) {
            return id;
        }
        for (String v : valori) {
            if (v != null && v.matches("\\d{1,18}")) {
                long n = Long.parseLong(v);
                if (n > 0) {
                    id.add(n);
                }
            }
        }
        return id;
    }

    // Un id, 0 se manca o non è valido
    public static long idOppureZero(HttpServletRequest request, String nome) {
        String valore = request.getParameter(nome);
        if (valore == null || !valore.matches("\\d{1,18}")) {
            return 0;
        }
        long id = Long.parseLong(valore);
        return id > 0 ? id : 0;
    }

    // Un anno a quattro cifre
    private static Integer anno(HttpServletRequest request, String nome) {
        String valore = request.getParameter(nome);
        if (valore == null || !valore.trim().matches("\\d{4}")) {
            return null;
        }
        return Integer.valueOf(valore.trim());
    }
}
