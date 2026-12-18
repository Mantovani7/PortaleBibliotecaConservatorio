package com.mycompany.conservatorylibrary.web.util;

import com.mycompany.conservatorylibrary.api.Scheda;
import com.mycompany.conservatorylibrary.model.Copia;
import com.mycompany.conservatorylibrary.model.Ebp;
import com.mycompany.conservatorylibrary.model.Livello;
import com.mycompany.conservatorylibrary.model.NuovoDocumento;
import com.mycompany.conservatorylibrary.model.Ruolo;
import com.mycompany.conservatorylibrary.persistent.dao.PersonaDAO;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

public final class ModuloDocumento {

    private ModuloDocumento() {
    }

    // Valore che indica che bisogna scriverlo
    public static final String NUOVO = "nuovo";
    // Copie massime in una volta sola
    private static final int COPIE_MASSIME = 20;

    // Legge i campi del modulo.
    public static NuovoDocumento leggi(HttpServletRequest request, long id) {

        NuovoDocumento bozza = new NuovoDocumento();
        bozza.setId(id);

        bozza.setIsbn(testo(request, Attributi.ISBN));
        bozza.setTitolo(testo(request, Attributi.TITOLO));
        bozza.setAnno(numero(request.getParameter(Attributi.ANNO)));
        bozza.setLingua(testo(request, Attributi.LINGUA));
        bozza.setPagine(numero(request.getParameter(Attributi.N_PAGINE)));
        bozza.setLivello(Livello.da(request.getParameter(Attributi.LIVELLO)));
        bozza.setLink(testo(request, Attributi.LINK));
        bozza.setRiassunto(testo(request, Attributi.ABSTRACT));
        bozza.setIndice(testo(request, Attributi.INDICE));
        bozza.setNote(testo(request, Attributi.NOTE));
        bozza.setEbp(Ebp.da(request.getParameter(Attributi.EBP)));

        bozza.setTipologiaId(id(request.getParameter(Attributi.TIPOLOGIA)));
        bozza.setCategoriaId(id(request.getParameter(Attributi.CATEGORIA)));

        editore(request, bozza);
        contributi(request, bozza);
        parole(request, bozza);
        soggetti(request, bozza);
        copie(request, bozza);

        return bozza;
    }

    // =====================================================================
    //  QUELLO CHE SERVE ALLA PAGINA
    // =====================================================================

    // Prepara gli attributi che la pagina si aspetta
    public static void prepara(HttpServletRequest request, Scheda scheda, NuovoDocumento bozza, PersonaDAO personaDAO) {

        request.setAttribute(Attributi.BOZZA, bozza);
        request.setAttribute(Attributi.PERSONE, personaDAO.elenco());
        request.setAttribute(Attributi.RUOLI, Ruolo.values());
        request.setAttribute(Attributi.LIVELLI, Livello.values());
        request.setAttribute(Attributi.VALORI_EBP, Ebp.values());
        request.setAttribute(Attributi.RIGHE, RigaContributore.elenco(request, scheda, bozza, personaDAO));
        request.setAttribute(Attributi.COPIE, RigaCopia.elenco(request, bozza));
        request.setAttribute(Attributi.RIGHE_TAG, RigaTag.elenco(request, bozza));
        request.setAttribute(Attributi.RIGHE_SH, RigaSh.elenco(request, bozza));

        request.setAttribute(Attributi.ID_TIPOLOGIA,
                scelta(request, Attributi.TIPOLOGIA, bozza == null ? 0 : bozza.getTipologiaId()));
        request.setAttribute(Attributi.ID_CATEGORIA,
                scelta(request, Attributi.CATEGORIA, bozza == null ? 0 : bozza.getCategoriaId()));
        request.setAttribute(Attributi.ID_CITTA,
                scelta(request, Attributi.CITTA_ID, bozza == null ? 0 : bozza.getEditoreCitta()));
        request.setAttribute(Attributi.ID_EDITORE,
                scelta(request, Attributi.EDITORE, bozza == null ? 0 : bozza.getEditoreId()));

        String livelloInviato = request.getParameter(Attributi.LIVELLO);
        request.setAttribute(Attributi.LIVELLO_SCELTO,
                (livelloInviato != null) ? Livello.da(livelloInviato)
                                         : (bozza == null ? null : bozza.getLivello()));

        String ebpInviato = request.getParameter(Attributi.EBP);
        request.setAttribute(Attributi.EBP_SCELTO,
                (ebpInviato != null) ? Ebp.da(ebpInviato)
                                     : (bozza == null ? null : bozza.getEbp()));
    }

    private static long scelta(HttpServletRequest request, String parametro, long inArchivio) {
        String inviato = request.getParameter(parametro);
        return (inviato == null) ? inArchivio : id(inviato);
    }

    // L'editore scelto, oppure quello da far nascere
    private static void editore(HttpServletRequest request, NuovoDocumento bozza) {

        String scelto = request.getParameter(Attributi.EDITORE);

        if (NUOVO.equals(scelto)) {
            bozza.setEditoreNuovo(testo(request, Attributi.EDITORE_NUOVO));
            bozza.setEditoreCitta(id(request.getParameter(Attributi.CITTA_ID)));
            return;
        }
        bozza.setEditoreId(id(scelto));
    }

    // Le righe dei contributori
    private static void contributi(HttpServletRequest request, NuovoDocumento bozza) {

        String[] chi = request.getParameterValues(Attributi.PERSONA_ID);
        if (chi == null) {
            return;
        }
        String[] ruoli = request.getParameterValues(Attributi.RUOLO);
        String[] nomi = request.getParameterValues(Attributi.NOME);
        String[] cognomi = request.getParameterValues(Attributi.COGNOME);

        for (int i = 0; i < chi.length; i++) {

            Ruolo ruolo = Ruolo.da(voce(ruoli, i));
            if (ruolo == null) {
                continue;
            }

            if (NUOVO.equals(chi[i])) {
                String nome = voce(nomi, i);
                String cognome = voce(cognomi, i);
                if (nome != null && cognome != null) {
                    bozza.getContributi().add(
                            new NuovoDocumento.Contributo(nome, cognome, ruolo));
                }
                continue;
            }

            long persona = id(chi[i]);
            if (persona > 0) {
                bozza.getContributi().add(new NuovoDocumento.Contributo(persona, ruolo));
            }
        }
    }

    // TAG scelti per il documento
    private static void parole(HttpServletRequest request, NuovoDocumento bozza) {

        String[] scelte = request.getParameterValues(Attributi.TAG_ID);
        if (scelte == null) {
            return;
        }
        String[] nuovi = request.getParameterValues(Attributi.TAG_NUOVO);

        List<Long> visti = new ArrayList<>();
        List<String> scritti = new ArrayList<>();

        for (int i = 0; i < scelte.length; i++) {

            if (NUOVO.equals(scelte[i])) {
                String nome = voce(nuovi, i);
                if (nome != null && !contiene(scritti, nome)) {
                    scritti.add(nome);
                    bozza.getTag().add(new NuovoDocumento.Parola(nome));
                }
                continue;
            }

            long id = id(scelte[i]);
            if (id > 0 && !visti.contains(id)) {
                visti.add(id);
                bozza.getTag().add(new NuovoDocumento.Parola(id));
            }
        }
    }
    private static void soggetti(HttpServletRequest request, NuovoDocumento bozza) {

        String[] scelte = request.getParameterValues(Attributi.SH_ID);
        if (scelte == null) {
            return;
        }
        String[] nuovi = request.getParameterValues(Attributi.SH_NUOVO);

        List<Long> visti = new ArrayList<>();
        List<String> scritti = new ArrayList<>();

        for (int i = 0; i < scelte.length; i++) {

            if (NUOVO.equals(scelte[i])) {
                String intestazione = voce(nuovi, i);
                if (intestazione != null && !contiene(scritti, intestazione)) {
                    scritti.add(intestazione);
                    bozza.getSh().add(new NuovoDocumento.Soggetto(intestazione));
                }
                continue;
            }

            long id = id(scelte[i]);
            if (id > 0 && !visti.contains(id)) {
                visti.add(id);
                bozza.getSh().add(new NuovoDocumento.Soggetto(id));
            }
        }
    }

    /** true se quella parola c'e' gia', a prescindere dalle maiuscole. */
    private static boolean contiene(List<String> elenco, String nome) {
        for (String scritto : elenco) {
            if (scritto.equalsIgnoreCase(nome)) {
                return true;
            }
        }
        return false;
    }

    // Le copie e le loro collocazioni
    private static void copie(HttpServletRequest request, NuovoDocumento bozza) {

        String[] dove = request.getParameterValues(Attributi.COLLOCAZIONE);
        if (dove == null || dove.length == 0) {
            return;
        }
        String[] identificativi = request.getParameterValues(Attributi.COPIA_ID);

        String[] prestabili = request.getParameterValues(Attributi.DISPONIBILE);

        int quante = Math.min(dove.length, COPIE_MASSIME);
        for (int i = 0; i < quante; i++) {
            bozza.getCopie().add(new Copia(
                    id(voce(identificativi, i)),
                    voce(dove, i),
                    !"no".equals(voce(prestabili, i))));
        }
    }

    private static String testo(HttpServletRequest request, String nome) {
        return voce(new String[]{request.getParameter(nome)}, 0);
    }

    private static String voce(String[] elenco, int i) {
        if (elenco == null || i >= elenco.length || elenco[i] == null) {
            return null;
        }
        String pulito = elenco[i].trim();
        return pulito.isEmpty() ? null : pulito;
    }

    private static Integer numero(String valore) {
        if (valore == null || !valore.trim().matches("\\d{1,7}")) {
            return null;
        }
        return Integer.valueOf(valore.trim());
    }

    private static long id(String valore) {
        if (valore == null || !valore.matches("\\d{1,18}")) {
            return 0;
        }
        return Long.parseLong(valore);
    }

}
