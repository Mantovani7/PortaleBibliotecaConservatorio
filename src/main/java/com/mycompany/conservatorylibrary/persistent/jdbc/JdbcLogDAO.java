package com.mycompany.conservatorylibrary.persistent.jdbc;

import com.mycompany.conservatorylibrary.model.TipoAccesso;
import com.mycompany.conservatorylibrary.persistent.ConnectionManager;
import com.mycompany.conservatorylibrary.model.TipoModifica;
import com.mycompany.conservatorylibrary.model.VoceAccesso;
import com.mycompany.conservatorylibrary.model.VoceModifica;
import com.mycompany.conservatorylibrary.persistent.dao.LogDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.sql.Types;
import java.time.Instant;
import java.time.ZoneOffset;

public class JdbcLogDAO extends AbstractJdbcDAO implements LogDAO {

    private static final int OGGETTO_MASSIMO = 40;
    private static final int RACCONTO_MASSIMO = 400;
    private static final int RIGHE_PREDEFINITE = 200;
    private static final int RIGHE_MASSIME = 2000;

    public JdbcLogDAO(ConnectionManager connectionManager) {
        super(connectionManager);
    }

    @Override
    public void accesso(long utenteId) {
        scrivi(TipoAccesso.ACCESSO, utenteId, null);
    }

    @Override
    public void uscita(long utenteId) {
        scrivi(TipoAccesso.USCITA, utenteId, null);
    }

    @Override
    public void scadenza(long utenteId, Instant quando) {
        scrivi(TipoAccesso.SCADENZA, utenteId, quando);
    }

    @Override
    public void fallito() {
        scrivi(TipoAccesso.FALLITO, 0, null);
    }

    @Override
    public void negato(long utenteId) {
        scrivi(TipoAccesso.NEGATO, utenteId, null);
    }

    private void scrivi(TipoAccesso tipo, long utenteId, Instant quando) {

        String query = (quando == null)
                ? "INSERT INTO log_accesso (utente_id, tipo) VALUES (?, ?)"
                : "INSERT INTO log_accesso (utente_id, tipo, data) VALUES (?, ?, ?)";

        try (Connection c = connectionManager.getConnection(); PreparedStatement ps = c.prepareStatement(query)) {

            if (utenteId > 0) {
                ps.setLong(1, utenteId);
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            ps.setInt(2, tipo.getCode());

            if (quando != null) {
                ps.setObject(3, quando.atOffset(ZoneOffset.UTC));
            }

            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println("[ERROR][LOG ACCESSO][" + tipo + "][" + e + "]");
        }
    }

    @Override
    public void modifica(long utenteId, TipoModifica azione, String oggetto, String testo) {

        if (azione == null || oggetto == null || testo == null) {
            return;
        }

        String query = "INSERT INTO log_modifica (utente_id, azione, oggetto, testo) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection c = connectionManager.getConnection(); PreparedStatement ps = c.prepareStatement(query)) {

            if (utenteId > 0) {
                ps.setLong(1, utenteId);
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            ps.setString(2, azione.getEtichetta());
            ps.setString(3, taglia(oggetto, OGGETTO_MASSIMO));
            ps.setString(4, taglia(testo, RACCONTO_MASSIMO));

            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println("[ERROR][LOG MODIFICA][" + e + "]");
        }
    }

    @Override
    public ArrayList<VoceModifica> modifiche(String ordine, boolean crescente, int quante) {

        String[] colonne = switch (ordine == null ? "" : ordine) {
            case "autore" ->
                new String[]{"lower(p.cognome)", "lower(p.nome)"};
            case "azione" ->
                new String[]{"l.azione"};
            case "oggetto" ->
                new String[]{"lower(l.oggetto)"};
            case "testo" ->
                new String[]{"lower(l.testo)"};
            default ->
                new String[]{"l.data"};
        };

        String verso = (crescente ? " ASC" : " DESC") + " NULLS LAST";

        StringBuilder ordinamento = new StringBuilder();
        for (String c : colonne) {
            if (ordinamento.length() > 0) {
                ordinamento.append(", ");
            }
            ordinamento.append(c).append(verso);
        }

        String query = "SELECT l.id, l.data, l.azione, l.oggetto, l.testo, "
                + "       u.id AS utente_id, p.nome, p.cognome "
                + "FROM log_modifica l "
                + "LEFT JOIN utente u  ON u.id = l.utente_id "
                + "LEFT JOIN persona p ON p.id = u.persona_id "
                + "ORDER BY " + ordinamento
                + ", l.id DESC "
                + "LIMIT ?";

        ArrayList<VoceModifica> ret = new ArrayList<>();

        try (Connection c = connectionManager.getConnection(); PreparedStatement ps = c.prepareStatement(query)) {

            ps.setInt(1, quante > 0 ? Math.min(quante, RIGHE_MASSIME) : RIGHE_PREDEFINITE);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ret.add(leggiVoce(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("[ERROR][LETTURA LOG MODIFICA][" + e + "]");
        }
        return ret;
    }

    @Override
    public long quanteModifiche() {

        try (Connection c = connectionManager.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT count(*) FROM log_modifica"); ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getLong(1) : 0;

        } catch (SQLException e) {
            System.out.println("[ERROR][CONTEGGIO LOG MODIFICA][" + e + "]");
            return 0;
        }
    }

    private static VoceModifica leggiVoce(ResultSet rs) throws SQLException {

        long utenteId = rs.getLong("utente_id");
        if (rs.wasNull()) {
            utenteId = 0;
        }

        String cognome = rs.getString("cognome");
        String autore = (cognome == null) ? null : cognome + ", " + rs.getString("nome");

        return new VoceModifica(
                rs.getLong("id"),
                rs.getTimestamp("data").toInstant(),
                utenteId,
                autore,
                TipoModifica.da(rs.getString("azione")),
                rs.getString("oggetto"),
                rs.getString("testo"));
    }

    private static String taglia(String testo, int massimo) {
        String pulito = testo.trim();
        return pulito.length() <= massimo ? pulito : pulito.substring(0, massimo - 1) + "…";
    }

    @Override
    public ArrayList<VoceAccesso> accessi(String ordine, boolean crescente, int quante) {

        String[] colonne = switch (ordine == null ? "" : ordine) {
            case "autore" ->
                new String[]{"lower(p.cognome)", "lower(p.nome)"};
            case "tipo" ->
                new String[]{"l.tipo"};
            default ->
                new String[]{"l.data"};
        };

        String verso = (crescente ? " ASC" : " DESC") + " NULLS LAST";

        StringBuilder ordinamento = new StringBuilder();
        for (String c : colonne) {
            if (ordinamento.length() > 0) {
                ordinamento.append(", ");
            }
            ordinamento.append(c).append(verso);
        }

        String query = "SELECT l.id, l.data, l.tipo, "
                + "       u.id AS utente_id, p.nome, p.cognome "
                + "FROM log_accesso l "
                + "LEFT JOIN utente u  ON u.id = l.utente_id "
                + "LEFT JOIN persona p ON p.id = u.persona_id "
                + "ORDER BY " + ordinamento
                + ", l.id DESC "
                + "LIMIT ?";

        ArrayList<VoceAccesso> ret = new ArrayList<>();

        try (Connection c = connectionManager.getConnection(); PreparedStatement ps = c.prepareStatement(query)) {

            ps.setInt(1, quante > 0 ? Math.min(quante, RIGHE_MASSIME) : RIGHE_PREDEFINITE);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ret.add(leggiAccesso(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("[ERROR][LETTURA LOG ACCESSO][" + e + "]");
        }
        return ret;
    }

    @Override
    public long quantiAccessi() {

        try (Connection c = connectionManager.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT count(*) FROM log_accesso"); ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getLong(1) : 0;

        } catch (SQLException e) {
            System.out.println("[ERROR][CONTEGGIO LOG ACCESSO][" + e + "]");
            return 0;
        }
    }

    private static VoceAccesso leggiAccesso(ResultSet rs) throws SQLException {

        long utenteId = rs.getLong("utente_id");
        if (rs.wasNull()) {
            utenteId = 0;
        }

        String cognome = rs.getString("cognome");
        String autore = (cognome == null) ? null : cognome + ", " + rs.getString("nome");

        return new VoceAccesso(
                rs.getLong("id"),
                rs.getTimestamp("data").toInstant(),
                utenteId,
                autore,
                TipoAccesso.da(rs.getInt("tipo")));
    }
}
