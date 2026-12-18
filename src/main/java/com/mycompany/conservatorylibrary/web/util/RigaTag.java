package com.mycompany.conservatorylibrary.web.util;

import com.mycompany.conservatorylibrary.model.NuovoDocumento;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

// Una riga del blocco delle parole chiave
public final class RigaTag {

    // Il valore dell'id come testo, "nuovo"
    private final String scelta;
    //  Il nome scritto quando la tendina dice "nuovo"
    private final String nome;

    public RigaTag(String scelta, String nome) {
        this.scelta = scelta;
        this.nome = nome;
    }

    public String getScelta() {
        return scelta;
    }

    public String getNome() {
        return nome;
    }

    // Le righe da mostrare
    public static List<RigaTag> elenco(HttpServletRequest request, NuovoDocumento bozza) {

        List<RigaTag> righe = new ArrayList<>();

        String[] scelte = request.getParameterValues(Attributi.TAG_ID);

        if (scelte != null) {
            String[] nomi = request.getParameterValues(Attributi.TAG_NUOVO);
            for (int i = 0; i < scelte.length; i++) {
                String scelta = scelte[i];
                String nome = (nomi != null && i < nomi.length) ? nomi[i] : null;
                if ((scelta == null || scelta.isBlank())
                        && (nome == null || nome.isBlank())) {
                    continue;
                }
                righe.add(new RigaTag(scelta, nome));
            }

        } else if (bozza != null) {
            for (NuovoDocumento.Parola parola : bozza.getTag()) {
                if (parola.getId() > 0) {
                    righe.add(new RigaTag(String.valueOf(parola.getId()), null));
                } else if (parola.daCreare()) {
                    righe.add(new RigaTag(ModuloDocumento.NUOVO, parola.getNome()));
                }
            }
        }

        righe.add(new RigaTag("", null));
        return righe;
    }
}
