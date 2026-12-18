package com.mycompany.conservatorylibrary.web.util;

import com.mycompany.conservatorylibrary.model.Copia;
import com.mycompany.conservatorylibrary.model.NuovoDocumento;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

// Una riga del blocco copie e collocazione
public class RigaCopia {
    // Numero di copie dichiarabili in una richiesta
    private static final int COPIE_MASSIME = 20;

    private final long id;
    private final String collocazione;
    private final boolean disponibile;

    private RigaCopia(long id, String collocazione, boolean disponibile) {
        this.id = id;
        this.collocazione = collocazione;
        this.disponibile = disponibile;
    }

    // Righe da mostrare nella pagina
    public static List<RigaCopia> elenco(HttpServletRequest request, NuovoDocumento documento) {

        List<RigaCopia> righe = daiParametri(request);

        if (righe.isEmpty() && documento != null) {
            for (Copia copia : documento.getCopie()) {
                righe.add(new RigaCopia(copia.getId(), copia.getCollocazione(),
                        copia.isDisponibile()));
            }
        }

        if (righe.isEmpty()) {
            righe.add(new RigaCopia(0, "", true));
        }
        return righe;
    }

    private static List<RigaCopia> daiParametri(HttpServletRequest request) {

        List<RigaCopia> righe = new ArrayList<>();

        String[] dove = request.getParameterValues(Attributi.COLLOCAZIONE);
        if (dove == null) {
            return righe;
        }
        String[] identificativi = request.getParameterValues(Attributi.COPIA_ID);
        String[] prestabili = request.getParameterValues(Attributi.DISPONIBILE);

        int quante = Math.min(dove.length, COPIE_MASSIME);
        for (int i = 0; i < quante; i++) {
            righe.add(new RigaCopia(
                    numero(voce(identificativi, i)),
                    voce(dove, i),
                    !"no".equals(voce(prestabili, i))));
        }
        return righe;
    }

    private static String voce(String[] elenco, int i) {
        if (elenco == null || i >= elenco.length || elenco[i] == null) {
            return "";
        }
        return elenco[i].trim();
    }

    private static long numero(String valore) {
        if (valore == null || !valore.matches("\\d{1,18}")) {
            return 0;
        }
        return Long.parseLong(valore);
    }

    public long getId() {
        return id;
    }

    public String getCollocazione() {
        return collocazione;
    }

    public boolean isDisponibile() {
        return disponibile;
    }
}
