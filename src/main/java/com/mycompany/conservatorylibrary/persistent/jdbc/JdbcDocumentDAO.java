package com.mycompany.conservatorylibrary.persistent.jdbc;

import com.mycompany.conservatorylibrary.model.Categoria;
import com.mycompany.conservatorylibrary.model.Copia;
import com.mycompany.conservatorylibrary.model.DocumentoDettagliato;
import com.mycompany.conservatorylibrary.model.Ebp;
import com.mycompany.conservatorylibrary.model.Livello;
import com.mycompany.conservatorylibrary.model.NuovoDocumento;
import com.mycompany.conservatorylibrary.model.Person;
import com.mycompany.conservatorylibrary.model.Ruolo;
import com.mycompany.conservatorylibrary.model.Sh;
import com.mycompany.conservatorylibrary.model.Tag;
import com.mycompany.conservatorylibrary.model.Tipologia;
import com.mycompany.conservatorylibrary.persistent.ConnectionManager;
import com.mycompany.conservatorylibrary.persistent.dao.DocumentDAO;
import java.net.URI;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class JdbcDocumentDAO extends AbstractJdbcDAO implements DocumentDAO {

    public JdbcDocumentDAO(ConnectionManager connectionManager) {
        super(connectionManager);
    }

    @Override
    public DocumentoDettagliato dettaglio(long id) {

        String query = "SELECT d.id, d.titolo, d.anno, d.isbn, d.n_pagine, d.link_catalogo, "
                + "d.\"abstract\", d.indice, d.livello, d.ebp, d.lingua, "
                + "e.nome AS editore, "
                + "t.id AS tipologia_id, t.nome AS tipologia_nome, "
                + "c.id AS categoria_id, c.nome AS categoria_nome, "
                + "EXISTS (SELECT 1 FROM copia cp "
                + "WHERE cp.documento_id = d.id AND cp.disponibile) AS disponibile "
                + "FROM documento d "
                + "JOIN tipologia t ON t.id = d.tipologia_id "
                + "LEFT JOIN editore e ON e.id = d.editore_id "
                + "LEFT JOIN categoria c ON c.id = d.categoria_id "
                + "WHERE d.id = ?";

        try (Connection c = connectionManager.getConnection(); PreparedStatement ps = c.prepareStatement(query)) {

            ps.setLong(1, id);

            DocumentoDettagliato documento;
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                documento = leggi(rs);
            }

            leggiContributi(c, documento);
            leggiTag(c, documento);
            leggiSh(c, documento);
            leggiCopie(c, documento);
            return documento;

        } catch (SQLException e) {
            System.out.println("[ERROR][DETTAGLIO DOCUMENTO][" + id + "][" + e + "]");
            return null;
        }
    }

    @Override
    public long idDaIsbn(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            return 0;
        }

        String query = "SELECT id FROM documento "
                + "WHERE regexp_replace(coalesce(isbn, ''), '[^0-9Xx]', '', 'g') = ?";

        try (Connection c = connectionManager.getConnection(); PreparedStatement ps = c.prepareStatement(query)) {

            ps.setString(1, isbn.replaceAll("[^0-9Xx]", ""));

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }

        } catch (SQLException e) {
            System.out.println("[ERROR][ISBN][" + isbn + "][" + e + "]");
            return 0;
        }
    }

    private static DocumentoDettagliato leggi(ResultSet rs) throws SQLException {

        DocumentoDettagliato d = new DocumentoDettagliato();
        d.setId(rs.getLong("id"));
        d.setTitolo(rs.getString("titolo"));
        d.setIsbn(rs.getString("isbn"));
        d.setRiassunto(rs.getString("abstract"));
        d.setIndice(rs.getString("indice"));
        d.setEditore(rs.getString("editore"));
        d.setEbp(Ebp.da(rs.getObject("ebp", Integer.class)));
        d.setDisponibile(rs.getBoolean("disponibile"));
        d.setTipologia(new Tipologia(rs.getLong("tipologia_id"), rs.getString("tipologia_nome")));

        int anno = rs.getInt("anno");
        d.setAnno(rs.wasNull() ? null : anno);

        int pagine = rs.getInt("n_pagine");
        d.setPagine(rs.wasNull() ? 0 : pagine);

        String lingua = rs.getString("lingua");
        if (lingua != null) {
            d.addLingua(lingua);
        }

        long categoriaId = rs.getLong("categoria_id");
        if (!rs.wasNull()) {
            d.getCategoria().add(new Categoria(categoriaId, rs.getString("categoria_nome")));
        }

        d.setLivello(Livello.da(rs.getObject("livello", Integer.class)));
        d.setUrl(indirizzo(rs.getString("link_catalogo")));
        return d;
    }

    private static void leggiContributi(Connection c, DocumentoDettagliato d) throws SQLException {

        String query = "SELECT co.ruolo, p.id, p.nome, p.cognome "
                + "FROM contributo co "
                + "JOIN persona p ON p.id = co.persona_id "
                + "WHERE co.documento_id = ? "
                + "ORDER BY co.ruolo, p.cognome, p.nome";

        try (PreparedStatement ps = c.prepareStatement(query)) {
            ps.setLong(1, d.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    d.addContributo(rs.getString("ruolo"),
                            new Person(rs.getLong("id"), rs.getString("nome"), rs.getString("cognome")));
                }
            }
        }
    }

    private static void leggiTag(Connection c, DocumentoDettagliato d) throws SQLException {

        String query = "SELECT t.id, t.nome "
                + "FROM documento_tag dt "
                + "JOIN tag t ON t.id = dt.tag_id "
                + "WHERE dt.documento_id = ? "
                + "ORDER BY t.nome";

        try (PreparedStatement ps = c.prepareStatement(query)) {
            ps.setLong(1, d.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    d.getTag().add(new Tag(rs.getLong("id"), rs.getString("nome")));
                }
            }
        }
    }

    private static void leggiSh(Connection c, DocumentoDettagliato d) throws SQLException {

        String query = "SELECT s.id, s.intestazione "
                + "FROM documento_sh ds "
                + "JOIN sh s ON s.id = ds.sh_id "
                + "WHERE ds.documento_id = ? "
                + "ORDER BY s.intestazione";

        try (PreparedStatement ps = c.prepareStatement(query)) {
            ps.setLong(1, d.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    d.getSh().add(new Sh(rs.getLong("id"), rs.getString("intestazione")));
                }
            }
        }
    }

    private static void leggiCopie(Connection c, DocumentoDettagliato d) throws SQLException {

        String query = "SELECT id, collocazione, disponibile "
                + "FROM copia "
                + "WHERE documento_id = ? "
                + "ORDER BY collocazione NULLS LAST, id";

        try (PreparedStatement ps = c.prepareStatement(query)) {
            ps.setLong(1, d.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    d.getCopie().add(new Copia(rs.getLong("id"),
                            rs.getString("collocazione"),
                            rs.getBoolean("disponibile")));
                }
            }
        }
    }

    @Override
    public long elimina(long id) {

        String conta = "SELECT count(*) FROM copia WHERE documento_id = ?";
        String cancella = "DELETE FROM documento WHERE id = ?";

        Connection c = null;
        try {
            c = connectionManager.getConnection();
            c.setAutoCommit(false);

            long copie;
            try (PreparedStatement ps = c.prepareStatement(conta)) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    copie = rs.getLong(1);
                }
            }

            int righe;
            try (PreparedStatement ps = c.prepareStatement(cancella)) {
                ps.setLong(1, id);
                righe = ps.executeUpdate();
            }

            if (righe == 0) {
                c.rollback();
                return -1;
            }

            c.commit();
            return copie;

        } catch (SQLException e) {
            annulla(c);
            System.out.println("[ERROR][ELIMINA DOCUMENTO][" + id + "][" + e + "]");
            return -1;

        } finally {
            chiudi(c);
        }
    }

    @Override
    public long inserisci(NuovoDocumento bozza) {

        if (bozza == null || bozza.cosaManca() != null) {
            return ERRORE;
        }

        Connection c = null;
        try {
            c = connectionManager.getConnection();
            c.setAutoCommit(false);

            long editore = editore(c, bozza);

            long id = scriviDocumento(c, bozza, editore);
            if (id == 0) {
                c.rollback();
                return 0;
            }

            scriviCopie(c, id, bozza.getCopie());
            scriviContributi(c, id, bozza.getContributi());
            scriviTag(c, id, bozza.getTag());
            scriviSh(c, id, bozza.getSh());

            c.commit();
            return id;

        } catch (SQLException e) {
            annulla(c);
            System.out.println("[ERROR][INSERIMENTO DOCUMENTO][" + e + "]");
            return ERRORE;

        } finally {
            chiudi(c);
        }
    }

    private static long scriviDocumento(Connection c, NuovoDocumento bozza, long editore)
            throws SQLException {

        String query = "INSERT INTO documento "
                + "(isbn, titolo, anno, lingua, n_pagine, livello, link_catalogo, "
                + " \"abstract\", indice, note, ebp, tipologia_id, categoria_id, editore_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON CONFLICT (isbn) DO NOTHING "
                + "RETURNING id";

        try (PreparedStatement ps = c.prepareStatement(query)) {

            ps.setString(1, soloCifre(bozza.getIsbn()));
            ps.setString(2, pulito(bozza.getTitolo()));
            intero(ps, 3, bozza.getAnno());
            ps.setString(4, pulito(bozza.getLingua()));
            intero(ps, 5, bozza.getPagine());
            intero(ps, 6, codice(bozza.getLivello()));
            ps.setString(7, pulito(bozza.getLink()));
            ps.setString(8, pulito(bozza.getRiassunto()));
            ps.setString(9, pulito(bozza.getIndice()));
            ps.setString(10, pulito(bozza.getNote()));
            intero(ps, 11, codice(bozza.getEbp()));
            ps.setLong(12, bozza.getTipologiaId());
            chiave(ps, 13, bozza.getCategoriaId());
            chiave(ps, 14, editore);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        }
    }

    private static long editore(Connection c, NuovoDocumento bozza) throws SQLException {

        if (!bozza.editoreDaCreare()) {
            return bozza.getEditoreId();
        }

        String nome = pulito(bozza.getEditoreNuovo());
        long id = 0;

        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO editore (nome) VALUES (?) "
                + "ON CONFLICT (nome) DO NOTHING RETURNING id")) {
            ps.setString(1, nome);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    id = rs.getLong(1);
                }
            }
        }

        if (id == 0) {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT id FROM editore WHERE nome = ?")) {
                ps.setString(1, nome);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        id = rs.getLong(1);
                    }
                }
            }
        }

        if (id > 0 && bozza.getEditoreCitta() > 0) {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO editore_citta (editore_id, citta_id) VALUES (?, ?) "
                    + "ON CONFLICT DO NOTHING")) {
                ps.setLong(1, id);
                ps.setLong(2, bozza.getEditoreCitta());
                ps.executeUpdate();
            }
        }
        return id;
    }

    private static void scriviCopie(Connection c, long documento,
            List<Copia> copie) throws SQLException {

        if (copie == null || copie.isEmpty()) {
            return;
        }

        String query = "INSERT INTO copia (documento_id, disponibile, collocazione) "
                + "VALUES (?, ?, ?)";

        try (PreparedStatement ps = c.prepareStatement(query)) {

            boolean qualcuna = false;
            for (Copia copia : copie) {
                String pulita = pulito(copia.getCollocazione());
                if (pulita == null) {
                    continue;
                }
                ps.setLong(1, documento);
                ps.setBoolean(2, copia.isDisponibile());
                ps.setString(3, pulita);
                ps.addBatch();
                qualcuna = true;
            }

            if (qualcuna) {
                ps.executeBatch();
            }
        }
    }

    private static void scriviContributi(Connection c, long documento,
            List<NuovoDocumento.Contributo> chi)
            throws SQLException {

        if (chi == null || chi.isEmpty()) {
            return;
        }

        String collega = "INSERT INTO contributo (documento_id, persona_id, ruolo) "
                + "VALUES (?, ?, ?) ON CONFLICT DO NOTHING";

        try (PreparedStatement ps = c.prepareStatement(collega)) {
            for (NuovoDocumento.Contributo contributo : chi) {

                if (!contributo.valido()) {
                    continue;
                }

                long persona = contributo.daCreare()
                        ? scriviPersona(c, contributo.getNome(), contributo.getCognome())
                        : contributo.getPersonaId();

                if (persona <= 0) {
                    continue;
                }

                ps.setLong(1, documento);
                ps.setLong(2, persona);
                ps.setString(3, contributo.getRuolo().getEtichetta());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void scriviTag(Connection c, long documento,
            List<NuovoDocumento.Parola> parole)
            throws SQLException {

        if (parole == null || parole.isEmpty()) {
            return;
        }

        String collega = "INSERT INTO documento_tag (documento_id, tag_id) "
                + "VALUES (?, ?) ON CONFLICT DO NOTHING";

        try (PreparedStatement ps = c.prepareStatement(collega)) {
            for (NuovoDocumento.Parola parola : parole) {

                if (!parola.valido()) {
                    continue;
                }

                long tag = parola.daCreare()
                        ? scriviParola(c, parola.getNome())
                        : parola.getId();

                if (tag <= 0) {
                    continue;
                }

                ps.setLong(1, documento);
                ps.setLong(2, tag);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static long scriviParola(Connection c, String nome) throws SQLException {

        String pulito = pulito(nome);
        if (pulito == null) {
            return 0;
        }

        long esistente = cercaParola(c, pulito);
        if (esistente > 0) {
            return esistente;
        }

        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO tag (nome) VALUES (?) ON CONFLICT (nome) DO NOTHING "
                + "RETURNING id")) {
            ps.setString(1, pulito);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        return cercaParola(c, pulito);
    }

    private static long cercaParola(Connection c, String nome) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id FROM tag WHERE lower(nome) = lower(?)")) {
            ps.setString(1, nome);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        }
    }

    private static void scriviSh(Connection c, long documento,
            List<NuovoDocumento.Soggetto> soggetti)
            throws SQLException {

        if (soggetti == null || soggetti.isEmpty()) {
            return;
        }

        String collega = "INSERT INTO documento_sh (documento_id, sh_id) "
                + "VALUES (?, ?) ON CONFLICT DO NOTHING";

        try (PreparedStatement ps = c.prepareStatement(collega)) {
            for (NuovoDocumento.Soggetto soggetto : soggetti) {

                if (!soggetto.valido()) {
                    continue;
                }

                long sh = soggetto.daCreare()
                        ? scriviSoggetto(c, soggetto.getIntestazione())
                        : soggetto.getId();

                if (sh <= 0) {
                    continue;
                }

                ps.setLong(1, documento);
                ps.setLong(2, sh);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static long scriviSoggetto(Connection c, String intestazione) throws SQLException {

        String pulito = pulito(intestazione);
        if (pulito == null) {
            return 0;
        }

        long esistente = cercaSoggetto(c, pulito);
        if (esistente > 0) {
            return esistente;
        }

        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO sh (intestazione) VALUES (?) ON CONFLICT (intestazione) "
                + "DO NOTHING RETURNING id")) {
            ps.setString(1, pulito);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        return cercaSoggetto(c, pulito);
    }

    private static long cercaSoggetto(Connection c, String intestazione) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id FROM sh WHERE lower(intestazione) = lower(?)")) {
            ps.setString(1, intestazione);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        }
    }

    private static void rifaiTag(Connection c, NuovoDocumento bozza) throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(
                "DELETE FROM documento_tag WHERE documento_id = ?")) {
            ps.setLong(1, bozza.getId());
            ps.executeUpdate();
        }
        scriviTag(c, bozza.getId(), bozza.getTag());
    }

    private static void rifaiSh(Connection c, NuovoDocumento bozza) throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(
                "DELETE FROM documento_sh WHERE documento_id = ?")) {
            ps.setLong(1, bozza.getId());
            ps.executeUpdate();
        }
        scriviSh(c, bozza.getId(), bozza.getSh());
    }

    private static long scriviPersona(Connection c, String nome, String cognome)
            throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO persona (nome, cognome) VALUES (?, ?) RETURNING id")) {
            ps.setString(1, pulito(nome));
            ps.setString(2, pulito(cognome));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        }
    }

    private static Integer codice(Livello livello) {
        return livello == null ? null : livello.getCodice();
    }

    private static Integer codice(Ebp ebp) {
        return ebp == null ? null : ebp.getCodice();
    }

    private static void intero(PreparedStatement ps, int posizione, Integer valore)
            throws SQLException {
        if (valore == null) {
            ps.setNull(posizione, Types.INTEGER);
        } else {
            ps.setInt(posizione, valore);
        }
    }

    private static void chiave(PreparedStatement ps, int posizione, long id)
            throws SQLException {
        if (id <= 0) {
            ps.setNull(posizione, Types.BIGINT);
        } else {
            ps.setLong(posizione, id);
        }
    }

    private static String pulito(String testo) {
        if (testo == null) {
            return null;
        }
        String s = testo.trim();
        return s.isEmpty() ? null : s;
    }

    private static String soloCifre(String isbn) {
        return isbn == null ? null : isbn.replaceAll("[^0-9Xx]", "");
    }

    @Override
    public NuovoDocumento bozza(long id) {

        if (id <= 0) {
            return null;
        }

        String query = "SELECT isbn, titolo, anno, lingua, n_pagine, livello, "
                + "       link_catalogo, \"abstract\", indice, note, ebp, "
                + "       tipologia_id, categoria_id, editore_id "
                + "FROM documento WHERE id = ?";

        try (Connection c = connectionManager.getConnection()) {

            NuovoDocumento bozza;
            try (PreparedStatement ps = c.prepareStatement(query)) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    bozza = leggiBozza(rs, id);
                }
            }

            leggiCopie(c, bozza);
            leggiTag(c, bozza);
            leggiSh(c, bozza);
            leggiContributi(c, bozza);
            return bozza;

        } catch (SQLException e) {
            System.out.println("[ERROR][BOZZA DOCUMENTO][" + id + "][" + e + "]");
            return null;
        }
    }

    private static NuovoDocumento leggiBozza(ResultSet rs, long id) throws SQLException {

        NuovoDocumento bozza = new NuovoDocumento();
        bozza.setId(id);

        bozza.setIsbn(rs.getString("isbn"));
        bozza.setTitolo(rs.getString("titolo"));
        bozza.setLingua(rs.getString("lingua"));
        bozza.setLivello(Livello.da(rs.getObject("livello", Integer.class)));
        bozza.setLink(rs.getString("link_catalogo"));
        bozza.setRiassunto(rs.getString("abstract"));
        bozza.setIndice(rs.getString("indice"));
        bozza.setNote(rs.getString("note"));
        bozza.setEbp(Ebp.da(rs.getObject("ebp", Integer.class)));

        int anno = rs.getInt("anno");
        bozza.setAnno(rs.wasNull() ? null : anno);

        int pagine = rs.getInt("n_pagine");
        bozza.setPagine(rs.wasNull() ? null : pagine);

        bozza.setTipologiaId(rs.getLong("tipologia_id"));
        bozza.setCategoriaId(rs.getLong("categoria_id"));
        bozza.setEditoreId(rs.getLong("editore_id"));

        return bozza;
    }

    private static void leggiCopie(Connection c, NuovoDocumento bozza) throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id, collocazione, disponibile FROM copia "
                + "WHERE documento_id = ? ORDER BY id")) {
            ps.setLong(1, bozza.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bozza.getCopie().add(new Copia(
                            rs.getLong("id"), rs.getString("collocazione"),
                            rs.getBoolean("disponibile")));
                }
            }
        }
    }

    private static void leggiTag(Connection c, NuovoDocumento bozza) throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(
                "SELECT t.id FROM documento_tag dt "
                + "JOIN tag t ON t.id = dt.tag_id "
                + "WHERE dt.documento_id = ? ORDER BY t.nome")) {

            ps.setLong(1, bozza.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bozza.getTag().add(new NuovoDocumento.Parola(rs.getLong("id")));
                }
            }
        }
    }

    private static void leggiSh(Connection c, NuovoDocumento bozza) throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(
                "SELECT s.id FROM documento_sh ds "
                + "JOIN sh s ON s.id = ds.sh_id "
                + "WHERE ds.documento_id = ? ORDER BY s.intestazione")) {

            ps.setLong(1, bozza.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bozza.getSh().add(new NuovoDocumento.Soggetto(rs.getLong("id")));
                }
            }
        }
    }

    private static void leggiContributi(Connection c, NuovoDocumento bozza) throws SQLException {

        String query = "SELECT co.persona_id, co.ruolo "
                + "FROM contributo co "
                + "JOIN persona p ON p.id = co.persona_id "
                + "WHERE co.documento_id = ? "
                + "ORDER BY co.ruolo, p.cognome, p.nome";

        try (PreparedStatement ps = c.prepareStatement(query)) {
            ps.setLong(1, bozza.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Ruolo ruolo = Ruolo.da(rs.getString("ruolo"));
                    if (ruolo != null) {
                        bozza.getContributi().add(new NuovoDocumento.Contributo(
                                rs.getLong("persona_id"), ruolo));
                    }
                }
            }
        }
    }

    @Override
    public long aggiorna(NuovoDocumento bozza) {

        if (bozza == null || !bozza.esiste() || bozza.cosaManca() != null) {
            return ERRORE;
        }

        Connection c = null;
        try {
            c = connectionManager.getConnection();
            c.setAutoCommit(false);

            long editore = editore(c, bozza);

            if (!scriviModifica(c, bozza, editore)) {
                c.rollback();
                return ERRORE;
            }

            rifaiContributi(c, bozza);
            rifaiTag(c, bozza);
            rifaiSh(c, bozza);
            allineaCopie(c, bozza);

            c.commit();
            return bozza.getId();

        } catch (SQLException e) {
            annulla(c);
            if ("23505".equals(e.getSQLState())) {
                System.out.println("[INFO][AGGIORNA DOCUMENTO][ISBN GIA' USATO]["
                        + bozza.getId() + "]");
                return 0;
            }

            System.out.println("[ERROR][AGGIORNA DOCUMENTO][" + bozza.getId() + "][" + e + "]");
            return ERRORE;

        } finally {
            chiudi(c);
        }
    }

    private static boolean scriviModifica(Connection c, NuovoDocumento bozza, long editore)
            throws SQLException {

        String query = "UPDATE documento SET "
                + "  isbn = ?, titolo = ?, anno = ?, lingua = ?, n_pagine = ?, "
                + "  livello = ?, link_catalogo = ?, \"abstract\" = ?, indice = ?, "
                + "  note = ?, ebp = ?, tipologia_id = ?, categoria_id = ?, editore_id = ? "
                + "WHERE id = ?";

        try (PreparedStatement ps = c.prepareStatement(query)) {

            ps.setString(1, soloCifre(bozza.getIsbn()));
            ps.setString(2, pulito(bozza.getTitolo()));
            intero(ps, 3, bozza.getAnno());
            ps.setString(4, pulito(bozza.getLingua()));
            intero(ps, 5, bozza.getPagine());
            intero(ps, 6, codice(bozza.getLivello()));
            ps.setString(7, pulito(bozza.getLink()));
            ps.setString(8, pulito(bozza.getRiassunto()));
            ps.setString(9, pulito(bozza.getIndice()));
            ps.setString(10, pulito(bozza.getNote()));
            intero(ps, 11, codice(bozza.getEbp()));
            ps.setLong(12, bozza.getTipologiaId());
            chiave(ps, 13, bozza.getCategoriaId());
            chiave(ps, 14, editore);
            ps.setLong(15, bozza.getId());

            return ps.executeUpdate() == 1;
        }
    }

    private static void rifaiContributi(Connection c, NuovoDocumento bozza) throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(
                "DELETE FROM contributo WHERE documento_id = ?")) {
            ps.setLong(1, bozza.getId());
            ps.executeUpdate();
        }
        scriviContributi(c, bozza.getId(), bozza.getContributi());
    }

    private static void allineaCopie(Connection c, NuovoDocumento bozza) throws SQLException {

        List<Long> tenute = new ArrayList<>();
        List<Copia> nuove = new ArrayList<>();

        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE copia SET collocazione = ?, disponibile = ? "
                + "WHERE id = ? AND documento_id = ?")) {

            boolean qualcuna = false;
            for (Copia copia : bozza.getCopie()) {

                String dove = pulito(copia.getCollocazione());
                if (dove == null) {
                    continue;
                }
                if (copia.getId() <= 0) {
                    nuove.add(copia);
                    continue;
                }
                ps.setString(1, dove);
                ps.setBoolean(2, copia.isDisponibile());
                ps.setLong(3, copia.getId());
                ps.setLong(4, bozza.getId());
                ps.addBatch();

                tenute.add(copia.getId());
                qualcuna = true;
            }
            if (qualcuna) {
                ps.executeBatch();
            }
        }

        togliCopie(c, bozza.getId(), tenute);
        scriviCopie(c, bozza.getId(), nuove);
    }

    private static void togliCopie(Connection c, long documento, List<Long> tenute)
            throws SQLException {

        StringBuilder query = new StringBuilder("DELETE FROM copia WHERE documento_id = ?");

        if (!tenute.isEmpty()) {
            query.append(" AND id NOT IN (");
            query.append("?,".repeat(tenute.size() - 1));
            query.append("?)");
        }

        try (PreparedStatement ps = c.prepareStatement(query.toString())) {
            ps.setLong(1, documento);
            for (int i = 0; i < tenute.size(); i++) {
                ps.setLong(i + 2, tenute.get(i));
            }
            ps.executeUpdate();
        }
    }

    private static void annulla(Connection c) {
        if (c == null) {
            return;
        }
        try {
            c.rollback();
        } catch (SQLException e) {
            // la connessione si chiude
        }
    }

    private static void chiudi(Connection c) {
        if (c == null) {
            return;
        }
        try {
            c.setAutoCommit(true);
        } catch (SQLException e) {
            // ignorata: si sta chiudendo
        }
        try {
            c.close();
        } catch (SQLException e) {
            // ignorata: si sta chiudendo
        }
    }

    private static java.net.URL indirizzo(String testo) {
        if (testo == null || testo.isBlank()) {
            return null;
        }
        try {
            return URI.create(testo.trim()).toURL();
        } catch (Exception e) {
            return null;
        }
    }
}
