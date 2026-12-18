package com.mycompany.conservatorylibrary.web.util;

import com.mycompany.conservatorylibrary.api.Scheda;
import com.mycompany.conservatorylibrary.model.Contributore;
import com.mycompany.conservatorylibrary.model.NuovoDocumento;
import com.mycompany.conservatorylibrary.model.Ruolo;
import com.mycompany.conservatorylibrary.persistent.dao.PersonaDAO;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

// Una riga del blocco di chi ci ha lavorato
public class RigaContributore {

    private static final int RIGHE_MASSIME = 20;

    // L'id scelto, "nuovo", oppure vuoto
    private final String scelta;

    private final String ruolo;
    private final String nome;
    private final String cognome;

    private RigaContributore(String scelta, String ruolo, String nome, String cognome) {
        this.scelta = scelta;
        this.ruolo = ruolo;
        this.nome = nome;
        this.cognome = cognome;
    }
    
    // Le righe da mostrare, da quelle appena inviate oppure quelle proposte dal catalogo
    public static List<RigaContributore> elenco(HttpServletRequest request, Scheda scheda, NuovoDocumento documento, PersonaDAO personaDAO) {

        List<RigaContributore> righe = daiParametri(request);

        if (righe.isEmpty() && documento != null) {
            righe = dalDocumento(documento);
        }
        if (righe.isEmpty() && scheda != null) {
            righe = dagliAutori(scheda, personaDAO);
        }

        righe.add(new RigaContributore("", "", "", ""));
        return righe;
    }

    // Contributi che il documento già possiede
    private static List<RigaContributore> dalDocumento(NuovoDocumento documento) {

        List<RigaContributore> righe = new ArrayList<>();

        for (NuovoDocumento.Contributo contributo : documento.getContributi()) {
            if (righe.size() >= RIGHE_MASSIME) {
                break;
            }
            righe.add(new RigaContributore(String.valueOf(contributo.getPersonaId()), 
                                            contributo.getRuolo() == null ? "" : contributo.getRuolo().getEtichetta(),
                                            "", ""));
        }
        return righe;
    }

    private static List<RigaContributore> daiParametri(HttpServletRequest request) {

        List<RigaContributore> righe = new ArrayList<>();

        String[] scelte = request.getParameterValues(Attributi.PERSONA_ID);
        if (scelte == null) {
            return righe;
        }
        String[] ruoli = request.getParameterValues(Attributi.RUOLO);
        String[] nomi = request.getParameterValues(Attributi.NOME);
        String[] cognomi = request.getParameterValues(Attributi.COGNOME);

        int quante = Math.min(scelte.length, RIGHE_MASSIME);
        for (int i = 0; i < quante; i++) {
            RigaContributore riga = new RigaContributore(voce(scelte, i), voce(ruoli, i), voce(nomi, i), voce(cognomi, i));

            if (!riga.vuota()) {
                righe.add(riga);
            }
        }
        return righe;
    }

    // Autori trovati dal catalogo messi come righe
    private static List<RigaContributore> dagliAutori(Scheda scheda, PersonaDAO personaDAO) {

        List<RigaContributore> righe = new ArrayList<>();

        for (String intero : scheda.getAutori()) {

            String[] diviso = nomeCognome(intero);
            if (diviso == null || righe.size() >= RIGHE_MASSIME) {
                continue;
            }

            long gia = giaInArchivio(personaDAO, diviso[0], diviso[1]);
            righe.add(gia > 0 ? new RigaContributore(String.valueOf(gia), Ruolo.AUTORE.getEtichetta(), "", "")
                    : new RigaContributore("nuovo", Ruolo.AUTORE.getEtichetta(), diviso[0], diviso[1]));
        }
        return righe;
    }

    static String[] nomeCognome(String intero) {

        if (intero == null || intero.isBlank()) {
            return null;
        }
        String pulito = intero.trim().replaceAll("\\s+", " ");

        int virgola = pulito.indexOf(',');
        if (virgola > 0 && virgola < pulito.length() - 1) {
            return new String[]{
                pulito.substring(virgola + 1).trim(),
                pulito.substring(0, virgola).trim()
            };
        }

        int spazio = pulito.lastIndexOf(' ');
        if (spazio < 0) {
            return new String[]{"", pulito};
        }
        return new String[]{pulito.substring(0, spazio), pulito.substring(spazio + 1)};
    }

    private static long giaInArchivio(PersonaDAO personaDAO, String nome, String cognome) {

        if (personaDAO == null
                || nome == null || nome.isBlank()
                || cognome == null || cognome.isBlank()) {
            return 0;
        }
        String cercata = cognome.trim() + ", " + nome.trim();

        for (Contributore c : personaDAO.simili(nome, cognome)) {
            if (cercata.equalsIgnoreCase(c.getEtichetta())) {
                return c.getId();
            }
        }
        return 0;
    }

    private static String voce(String[] elenco, int i) {
        if (elenco == null || i >= elenco.length || elenco[i] == null) {
            return "";
        }
        return elenco[i].trim();
    }

    public boolean vuota() {
        return scelta.isEmpty() && ruolo.isEmpty() && nome.isEmpty() && cognome.isEmpty();
    }

    public String getScelta() {
        return scelta;
    }

    public String getRuolo() {
        return ruolo;
    }

    public String getNome() {
        return nome;
    }

    public String getCognome() {
        return cognome;
    }
}
