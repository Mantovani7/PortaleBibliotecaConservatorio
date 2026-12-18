package com.mycompany.conservatorylibrary.web.util;

import com.mycompany.conservatorylibrary.model.NuovoDocumento;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

public final class RigaSh {

    // L'id scelto nella tendina, "nuovo"
    private final String scelta;

    // L'intestazione scritta, quando è "nuovo"
    private final String intestazione;

    public RigaSh(String scelta, String intestazione) {
        this.scelta = scelta;
        this.intestazione = intestazione;
    }

    public String getScelta() {
        return scelta;
    }

    public String getIntestazione() {
        return intestazione;
    }

    // Le righe da disegnare
    public static List<RigaSh> elenco(HttpServletRequest request, NuovoDocumento bozza) {

        List<RigaSh> righe = new ArrayList<>();

        String[] scelte = request.getParameterValues(Attributi.SH_ID);

        if (scelte != null) {

            String[] intestazioni = request.getParameterValues(Attributi.SH_NUOVO);

            for (int i = 0; i < scelte.length; i++) {
                String scelta = scelte[i];
                String intestazione =
                        (intestazioni != null && i < intestazioni.length) ? intestazioni[i] : null;

                if ((scelta == null || scelta.isBlank())
                        && (intestazione == null || intestazione.isBlank())) {
                    continue;
                }
                righe.add(new RigaSh(scelta, intestazione));
            }

        } else if (bozza != null) {

            for (NuovoDocumento.Soggetto soggetto : bozza.getSh()) {
                if (soggetto.getId() > 0) {
                    righe.add(new RigaSh(String.valueOf(soggetto.getId()), null));
                } else if (soggetto.daCreare()) {
                    righe.add(new RigaSh(ModuloDocumento.NUOVO, soggetto.getIntestazione()));
                }
            }
        }

        righe.add(new RigaSh("", null));
        return righe;
    }
}
