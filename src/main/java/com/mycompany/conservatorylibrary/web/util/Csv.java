package com.mycompany.conservatorylibrary.web.util;

import java.io.IOException;
import java.io.Writer;
import java.util.List;

public final class Csv {

    public static final char SEPARATORE = ';';

    // Fine riga del formato
    public static final String FINE_RIGA = "\r\n";
    // UTF-8
    public static final char BOM = '﻿';

    private final Writer uscita;
    private boolean primaRiga = true;

    public Csv(Writer uscita) {
        this.uscita = uscita;
    }

    // Riga di valori già pronti
    public void riga(List<String> campi) throws IOException {

        if (primaRiga) {
            uscita.write(BOM);
            primaRiga = false;
        }

        StringBuilder r = new StringBuilder();
        for (int i = 0; i < campi.size(); i++) {
            if (i > 0) {
                r.append(SEPARATORE);
            }
            r.append(campo(campi.get(i)));
        }
        r.append(FINE_RIGA);
        uscita.write(r.toString());
    }

    static String campo(String valore) {

        if (valore == null || valore.isEmpty()) {
            return "";
        }

        String v = valore;
        char primo = v.charAt(0);
        if (primo == '=' || primo == '+' || primo == '@') {
            v = "'" + v;
        }

        boolean serve = v.indexOf(SEPARATORE) >= 0
                     || v.indexOf('"') >= 0
                     || v.indexOf('\n') >= 0
                     || v.indexOf('\r') >= 0;

        if (!serve) {
            return v;
        }
        return '"' + v.replace("\"", "\"\"") + '"';
    }

    public static String numero(Integer n) {
        return (n == null || n == 0) ? "" : String.valueOf(n);
    }

    public static String testo(String valore) {
        return valore == null ? "" : valore;
    }
}
