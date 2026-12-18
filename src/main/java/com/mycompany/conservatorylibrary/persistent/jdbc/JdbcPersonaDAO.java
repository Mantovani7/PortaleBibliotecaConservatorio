package com.mycompany.conservatorylibrary.persistent.jdbc;

import com.mycompany.conservatorylibrary.model.Contributore;
import com.mycompany.conservatorylibrary.persistent.ConnectionManager;
import com.mycompany.conservatorylibrary.persistent.dao.PersonaDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class JdbcPersonaDAO extends AbstractJdbcDAO implements PersonaDAO {

    private static final String COLONNE = "SELECT p.id, p.nome, p.cognome, "
          + "(SELECT count(DISTINCT documento_id) FROM contributo "
          + "WHERE persona_id = p.id) AS documenti, "
          + "EXISTS (SELECT 1 FROM utente u WHERE u.persona_id = p.id) AS account "
          + "FROM persona p ";

    private static final String SOLO_CONTRIBUTORI = "WHERE EXISTS (SELECT 1 FROM contributo co WHERE co.persona_id = p.id) "
          + "OR NOT EXISTS (SELECT 1 FROM utente u WHERE u.persona_id = p.id) ";

    public JdbcPersonaDAO(ConnectionManager connectionManager) {
        super(connectionManager);
    }

    @Override
    public ArrayList<Contributore> elenco() {

        String query = COLONNE + SOLO_CONTRIBUTORI
                     + "ORDER BY lower(p.cognome), lower(p.nome)";
        ArrayList<Contributore> ret = new ArrayList<>();

        try (Connection c = connectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ret.add(leggi(rs));
            }

        } catch (SQLException e) {
            System.out.println("[ERROR][ELENCO PERSONE][" + e + "]");
        }
        return ret;
    }

    @Override
    public ArrayList<Contributore> simili(String nome, String cognome) {

        ArrayList<Contributore> ret = new ArrayList<>();
        if (vuoto(nome) || vuoto(cognome)) {
            return ret;
        }
        
        String query = COLONNE
          + "WHERE lower(p.cognome || ' ' || p.nome) = lower(?) "
          + "OR similarity(lower(p.cognome || ' ' || p.nome), lower(?)) > 0.6 "
          + "ORDER BY similarity(lower(p.cognome || ' ' || p.nome), lower(?)) DESC "
          + "LIMIT 5";

        String intero = cognome.trim() + " " + nome.trim();

        try (Connection c = connectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(query)) {

            ps.setString(1, intero);
            ps.setString(2, intero);
            ps.setString(3, intero);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ret.add(leggi(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("[ERROR][OMONIMI PERSONA][" + e + "]");
        }
        return ret;
    }

    @Override
    public long aggiungi(String nome, String cognome) {

        if (vuoto(nome) || vuoto(cognome)) {
            return 0;
        }

        String query = "INSERT INTO persona (nome, cognome) VALUES (?, ?) RETURNING id";

        try (Connection c = connectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(query)) {

            ps.setString(1, nome.trim());
            ps.setString(2, cognome.trim());

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }

        } catch (SQLException e) {
            System.out.println("[ERROR][INSERIMENTO PERSONA][" + e + "]");
            return 0;
        }
    }

    @Override
    public long elimina(long id) {

        if (id <= 0) {
            return -1;
        }

        try (Connection c = connectionManager.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT 1 FROM utente WHERE persona_id = ? LIMIT 1")) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return HA_ACCOUNT;
                    }
                }
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT count(DISTINCT documento_id) FROM contributo WHERE persona_id = ?")) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getLong(1) > 0) {
                        return rs.getLong(1);
                    }
                }
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "DELETE FROM persona WHERE id = ?")) {
                ps.setLong(1, id);
                return ps.executeUpdate() == 1 ? 0 : -1;
            }

        } catch (SQLException e) {
            System.out.println("[ERROR][ELIMINA PERSONA][" + id + "][" + e + "]");
            return -1;
        }
    }

    private static Contributore leggi(ResultSet rs) throws SQLException {
        Contributore c = new Contributore(
                rs.getLong("id"), rs.getString("nome"), rs.getString("cognome"));
        c.setDocumenti(rs.getLong("documenti"));
        c.setAccount(rs.getBoolean("account"));
        return c;
    }

    private static boolean vuoto(String s) {
        return s == null || s.isBlank();
    }
}
