package com.mycompany.conservatorylibrary.persistent.jdbc;

import com.mycompany.conservatorylibrary.model.Documento;
import com.mycompany.conservatorylibrary.model.Ebp;
import com.mycompany.conservatorylibrary.model.Livello;
import com.mycompany.conservatorylibrary.model.Person;
import com.mycompany.conservatorylibrary.model.RigaCatalogo;
import com.mycompany.conservatorylibrary.model.Tipologia;
import com.mycompany.conservatorylibrary.persistent.ConnectionManager;
import com.mycompany.conservatorylibrary.persistent.dao.SearchDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcSearchDAO extends AbstractJdbcDAO implements SearchDAO {

    private static final int RIGHE_MASSIME = 5000;

    public JdbcSearchDAO(ConnectionManager connectionManager) {
        super(connectionManager);
    }

    @Override
    public ArrayList<Documento> cerca(String testo, List<Long> tipologie, List<Long> categorie,
                                      long tag, long sh, Integer annoDa, Integer annoA,
                                      String ordine, int pagina, int perPagina) {
        ArrayList<Documento> ret = new ArrayList<>();
        List<Object> valori = new ArrayList<>();
        String dove = condizioni(testo, tipologie, categorie, tag, sh, annoDa, annoA, valori);
        String ordinamento = ordinamento(ordine);

        String query = "WITH trovati AS ( "
                     + "  SELECT d.id FROM documento d "
                     + "  WHERE " + dove
                     + "  ORDER BY " + ordinamento + " "
                     + "  LIMIT ? OFFSET ? ) "
                     + "SELECT d.id, d.titolo, d.anno, d.ebp, d.lingua, "
                     + "e.nome AS editore, "
                     + "t.id AS tipologia_id, t.nome AS tipologia_nome, "
                     + "p.id AS persona_id, p.nome AS persona_nome, p.cognome, co.ruolo "
                     + "FROM trovati f "
                     + "JOIN documento d ON d.id = f.id "
                     + "JOIN tipologia t ON t.id = d.tipologia_id "
                     + "LEFT JOIN editore e ON e.id = d.editore_id "
                     + "LEFT JOIN contributo co ON co.documento_id = d.id "
                     + "LEFT JOIN persona p ON p.id = co.persona_id "
                     + "ORDER BY " + ordinamento + ", p.cognome, p.nome";

        try (Connection c = connectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(query)) {

            int i = lega(ps, valori);
            ps.setInt(i++, limite(perPagina));
            ps.setInt(i++, salto(pagina, perPagina));

            leggiRisultati(ps, ret);

        } catch (SQLException e) {
            System.out.println("[ERROR][RICERCA][" + e + "]");
        }

        return ret;
    }

    @Override
    public long conta(String testo, List<Long> tipologie, List<Long> categorie,
                      long tag, long sh, Integer annoDa, Integer annoA) {

        List<Object> valori = new ArrayList<>();
        String dove = condizioni(testo, tipologie, categorie, tag, sh, annoDa, annoA, valori);

        String query = "SELECT count(*) FROM documento d WHERE " + dove;

        try (Connection c = connectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(query)) {

            lega(ps, valori);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }

        } catch (SQLException e) {
            System.out.println("[ERROR][CONTEGGIO][" + e + "]");
            return 0;
        }
    }

    @Override
    public ArrayList<RigaCatalogo> esporta(String testo, List<Long> tipologie,
                                           List<Long> categorie, long tag, long sh,
                                           Integer annoDa, Integer annoA,
                                           String ordine, int quante) {

        ArrayList<RigaCatalogo> ret = new ArrayList<>();
        List<Object> valori = new ArrayList<>();
        String dove = condizioni(testo, tipologie, categorie, tag, sh, annoDa, annoA, valori);

        String query = "SELECT d.id, d.titolo, d.anno, d.n_pagine, d.isbn, d.lingua, "
                     + "d.livello, d.ebp, d.\"abstract\", d.indice, d.note, "
                     + "d.link_catalogo, "
                     + "e.nome AS editore, c.nome AS categoria, t.nome AS tipologia, "
                     + "(SELECT string_agg(ci.nome, '; ' ORDER BY ci.nome) "
                     + "FROM editore_citta ec "
                     + "JOIN citta ci ON ci.id = ec.citta_id "
                     + "WHERE ec.editore_id = d.editore_id) AS citta, "
                     + "(SELECT string_agg(p.cognome || ', ' || p.nome, '; ' "
                     + "ORDER BY p.cognome, p.nome) "
                     + "FROM contributo co "
                     + "JOIN persona p ON p.id = co.persona_id "
                     + "WHERE co.documento_id = d.id) AS autori, "
                     + "(SELECT string_agg(g.nome, '; ' ORDER BY g.nome) "
                     + "FROM documento_tag dt "
                     + "JOIN tag g ON g.id = dt.tag_id "
                     + "WHERE dt.documento_id = d.id) AS etichette, "
                     + "(SELECT string_agg(s.intestazione, '; ' ORDER BY s.intestazione) "
                     + "FROM documento_sh ds "
                     + "JOIN sh s ON s.id = ds.sh_id "
                     + "WHERE ds.documento_id = d.id) AS soggetti, "
                     + "(SELECT string_agg(cp.collocazione, '; ' ORDER BY cp.collocazione) "
                     + "FROM copia cp "
                     + "WHERE cp.documento_id = d.id) AS collocazione "
                     + "FROM documento d "
                     + "JOIN tipologia t ON t.id = d.tipologia_id "
                     + "LEFT JOIN editore e ON e.id = d.editore_id "
                     + "LEFT JOIN categoria c ON c.id = d.categoria_id "
                     + "WHERE " + dove + " "
                     + "ORDER BY " + ordinamento(ordine) + " "
                     + "LIMIT ?";

        try (Connection c = connectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(query)) {

            int i = lega(ps, valori);
            ps.setInt(i, Math.min(Math.max(quante, 1), RIGHE_MASSIME));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ret.add(leggiRiga(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("[ERROR][ESPORTAZIONE][" + e + "]");
        }

        return ret;
    }

    private static RigaCatalogo leggiRiga(ResultSet rs) throws SQLException {
        return new RigaCatalogo(
                rs.getLong("id"),
                rs.getString("titolo"),
                rs.getString("autori"),
                rs.getObject("anno", Integer.class),
                rs.getObject("n_pagine", Integer.class),
                rs.getString("editore"),
                rs.getString("citta"),
                rs.getString("lingua"),
                rs.getString("isbn"),
                rs.getString("categoria"),
                spezza(rs.getString("etichette")),
                spezza(rs.getString("soggetti")),
                Ebp.etichettaDi(Ebp.da(rs.getObject("ebp", Integer.class))),
                Livello.etichettaDi(Livello.da(rs.getObject("livello", Integer.class))),
                rs.getString("tipologia"),
                rs.getString("collocazione"),
                rs.getString("note"),
                rs.getString("abstract"),
                rs.getString("indice"),
                rs.getString("link_catalogo"));
    }

    private static List<String> spezza(String unito) {
        List<String> voci = new ArrayList<>();
        if (unito == null || unito.isBlank()) {
            return voci;
        }
        for (String v : unito.split(";")) {
            String pulito = v.trim();
            if (!pulito.isEmpty()) {
                voci.add(pulito);
            }
        }
        return voci;
    }

    private static String condizioni(String testo, List<Long> tipologie, List<Long> categorie,
                                     long tag, long sh, Integer annoDa, Integer annoA,
                                     List<Object> valori) {

        List<String> parti = new ArrayList<>();

        // Search Bar
        String parola = (testo == null) ? "" : testo.trim();
        if (!parola.isEmpty()) {
            parti.add(condizioneTesto(parola, valori));
        }

        // Tipologie e categorie
        if (tipologie != null && !tipologie.isEmpty()) {
            parti.add("d.tipologia_id IN (" + segnaposti(tipologie.size()) + ")");
            valori.addAll(tipologie);
        }
        if (categorie != null && !categorie.isEmpty()) {
            parti.add("d.categoria_id IN (" + segnaposti(categorie.size()) + ")");
            valori.addAll(categorie);
        }

        // Tag
        if (tag > 0) {
            parti.add("EXISTS (SELECT 1 FROM documento_tag dt "
                    + "WHERE dt.documento_id = d.id AND dt.tag_id = ?)");
            valori.add(tag);
        }
        
        // Sh
        if (sh > 0) {
            parti.add("EXISTS (SELECT 1 FROM documento_sh ds2 "
                    + "WHERE ds2.documento_id = d.id AND ds2.sh_id = ?)");
            valori.add(sh);
        }

        // Intervallo anni
        if (annoDa != null) {
            parti.add("d.anno >= ?");
            valori.add(annoDa);
        }
        if (annoA != null) {
            parti.add("d.anno <= ?");
            valori.add(annoA);
        }

        // nessun filtro: tutto l'archivio
        if (parti.isEmpty()) {
            return "true";
        }
        return String.join(" AND ", parti);
    }

    private static String condizioneTesto(String parola, List<Object> valori) {
        String like = "%" + parola + "%";

        StringBuilder w = new StringBuilder(
              "( d.titolo ILIKE ? "
            + "  OR d.lingua ILIKE ? "
            + "  OR EXISTS (SELECT 1 FROM editore ed "
            + "  WHERE ed.id = d.editore_id AND ed.nome ILIKE ?) "
            + "  OR EXISTS (SELECT 1 FROM contributo co2 "
            + "  JOIN persona p2 ON p2.id = co2.persona_id "
            + "  WHERE co2.documento_id = d.id "
            + "  AND (p2.cognome ILIKE ? OR p2.nome ILIKE ?)) "
            + "  OR EXISTS (SELECT 1 FROM documento_sh ds "
            + "  JOIN sh s ON s.id = ds.sh_id "
            + "  WHERE ds.documento_id = d.id AND s.intestazione ILIKE ?) "
            + "  OR EXISTS (SELECT 1 FROM documento_tag dt2 "
            + "  JOIN tag g ON g.id = dt2.tag_id "
            + "  WHERE dt2.documento_id = d.id AND g.nome ILIKE ?) "
            + "  OR EXISTS (SELECT 1 FROM categoria ca "
            + "  WHERE ca.id = d.categoria_id AND ca.nome ILIKE ?) ");

        for (int k = 0; k < 8; k++) {
            valori.add(like);
        }

        String isbn = parola.replaceAll("[^0-9Xx]", "").toUpperCase();
        if (!isbn.isEmpty()) {
            w.append("OR regexp_replace(coalesce(d.isbn, ''), '[^0-9Xx]', '', 'g') = ? ");
            valori.add(isbn);
        }
        if (parola.matches("\\d{4}")) {
            w.append("OR d.anno = ? ");
            valori.add(Integer.parseInt(parola));
        }

        w.append(")");
        return w.toString();
    }

    private static String segnaposti(int quanti) {
        StringBuilder s = new StringBuilder();
        for (int k = 0; k < quanti; k++) {
            s.append(k == 0 ? "?" : ", ?");
        }
        return s.toString();
    }

    private static String ordinamento(String ordine) {
        if ("anno".equals(ordine))   return "d.anno DESC NULLS LAST, d.titolo, d.id";
        if ("annoSu".equals(ordine)) return "d.anno ASC NULLS LAST, d.titolo, d.id";
        return "d.titolo, d.id";
    }

    private static int lega(PreparedStatement ps, List<Object> valori) throws SQLException {
        int i = 1;
        for (Object v : valori) {
            ps.setObject(i++, v);
        }
        return i;
    }

    private static int limite(int perPagina) {
        return Math.min(Math.max(perPagina, 1), 100);
    }

    private static int salto(int pagina, int perPagina) {
        return (Math.max(pagina, 1) - 1) * limite(perPagina);
    }

    private void leggiRisultati(PreparedStatement ps, ArrayList<Documento> ret) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            Documento corrente = null;

            while (rs.next()) {
                long id = rs.getLong("id");

                if (corrente == null || corrente.getId() != id) {
                    corrente = leggiDocumento(rs);
                    ret.add(corrente);
                }

                long personaId = rs.getLong("persona_id");
                if (!rs.wasNull()) {
                    corrente.addContribuente(new Person(personaId, rs.getString("persona_nome"), rs.getString("cognome")));
                }
            }
        }
    }

    private Documento leggiDocumento(ResultSet rs) throws SQLException {
        Documento d = new Documento();
        d.setId(rs.getLong("id"));
        d.setTitolo(rs.getString("titolo"));
        d.setAnno(rs.getObject("anno", Integer.class));
        d.setEbp(Ebp.da(rs.getObject("ebp", Integer.class)));
        d.setEditore(rs.getString("editore"));
        d.setTipologia(new Tipologia(rs.getLong("tipologia_id"), rs.getString("tipologia_nome")));

        String lingua = rs.getString("lingua");
        if (lingua != null) {
            d.addLingua(lingua);
        }
        return d;
    }
}
