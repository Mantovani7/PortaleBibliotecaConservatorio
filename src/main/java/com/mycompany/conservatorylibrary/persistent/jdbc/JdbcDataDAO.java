package com.mycompany.conservatorylibrary.persistent.jdbc;

import com.mycompany.conservatorylibrary.model.Categoria;
import com.mycompany.conservatorylibrary.model.Citta;
import com.mycompany.conservatorylibrary.model.Editore;
import com.mycompany.conservatorylibrary.model.Sh;
import com.mycompany.conservatorylibrary.model.Tag;
import com.mycompany.conservatorylibrary.model.Tipologia;
import com.mycompany.conservatorylibrary.persistent.ConnectionManager;
import com.mycompany.conservatorylibrary.persistent.dao.DataDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class JdbcDataDAO extends AbstractJdbcDAO implements DataDAO {

    public JdbcDataDAO(ConnectionManager connectionManager) {
        super(connectionManager);
    }

    @Override
    public ArrayList<Categoria> getCategoria() {
        ArrayList<Categoria> ret = new ArrayList<>();
        String query = "SELECT id, nome FROM categoria ORDER BY nome";

        try (Connection c = connectionManager.getConnection(); PreparedStatement ps = c.prepareStatement(query); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ret.add(new Categoria(rs.getLong("id"), rs.getString("nome")));
            }

        } catch (SQLException e) {
            System.out.println("[ERROR][HOME CATEGORIA MENU][" + e + "]");
        }

        return ret;
    }

    @Override
    public Map<Tipologia, Long> getNumberOfType() {
        // Mappa per mantenere l'odine della query
        Map<Tipologia, Long> ret = new LinkedHashMap<>();
        String query = "SELECT t.id, t.nome, count(d.id) AS quantita "
                + "FROM tipologia t "
                + "LEFT JOIN documento d ON d.tipologia_id = t.id "
                + "GROUP BY t.id, t.nome "
                + "ORDER BY t.id";
        try (Connection c = connectionManager.getConnection(); PreparedStatement ps = c.prepareStatement(query); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Tipologia tipologia = new Tipologia(rs.getLong("id"), rs.getString("nome"));
                ret.put(tipologia, rs.getLong("quantita"));
            }

        } catch (SQLException e) {
            System.out.println("[ERROR][HOME TIPOLOGIA MENU][" + e + "]");
        }

        // restituisce la mappa in sola lettura
        return Collections.unmodifiableMap(ret);
    }

    @Override
    public ArrayList<Tag> getTag() {
        ArrayList<Tag> ret = new ArrayList<>();
        String query = "SELECT id, nome FROM tag ORDER BY nome";

        try (Connection c = connectionManager.getConnection(); PreparedStatement ps = c.prepareStatement(query); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ret.add(new Tag(rs.getLong("id"), rs.getString("nome")));
            }

        } catch (SQLException e) {
            System.out.println("[ERROR][HOME TAG MENU][" + e + "]");
        }
        return ret;
    }

    @Override
    public ArrayList<Sh> getSh() {
        ArrayList<Sh> ret = new ArrayList<>();
        String query = "SELECT id, intestazione FROM sh ORDER BY intestazione";

        try (Connection c = connectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ret.add(new Sh(rs.getLong("id"), rs.getString("intestazione")));
            }

        } catch (SQLException e) {
            System.out.println("[ERROR][VOCABOLARIO SH][" + e + "]");
        }
        return ret;
    }

    @Override
    public long addTag(String nome) {
        return inserisci("tag", nome);
    }

    @Override
    public Map<Editore, Long> getEditori() {

        String query = "SELECT e.id, e.nome, count(d.id) AS quantita "
                     + "FROM editore e "
                     + "LEFT JOIN documento d ON d.editore_id = e.id "
                     + "GROUP BY e.id, e.nome "
                     + "ORDER BY e.nome";

        Map<Editore, Long> ret = new LinkedHashMap<>();

        try (Connection c = connectionManager.getConnection()) {

            Map<Long, Editore> perId = new LinkedHashMap<>();

            try (PreparedStatement ps = c.prepareStatement(query);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Editore e = new Editore(rs.getLong("id"), rs.getString("nome"));
                    perId.put(e.getId(), e);
                    ret.put(e, rs.getLong("quantita"));
                }
            }

            String sedi = "SELECT ec.editore_id, c.id, c.nome "
                        + "FROM editore_citta ec "
                        + "JOIN citta c ON c.id = ec.citta_id "
                        + "ORDER BY c.nome";

            try (PreparedStatement ps = c.prepareStatement(sedi);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Editore e = perId.get(rs.getLong("editore_id"));
                    if (e != null) {
                        e.getCitta().add(new Citta(rs.getLong("id"), rs.getString("nome")));
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("[ERROR][ELENCO EDITORI][" + e + "]");
        }

        return Collections.unmodifiableMap(ret);
    }

    @Override
    public ArrayList<Editore> similiEditore(String nome) {

        ArrayList<Editore> ret = new ArrayList<>();
        if (nome == null || nome.isBlank()) {
            return ret;
        }

        String query = "SELECT id, nome FROM editore "
                     + "WHERE lower(nome) = lower(?) "
                     + "   OR similarity(lower(nome), lower(?)) > 0.6 "
                     + "ORDER BY similarity(lower(nome), lower(?)) DESC "
                     + "LIMIT 5";

        try (Connection c = connectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(query)) {

            String pulito = nome.trim();
            ps.setString(1, pulito);
            ps.setString(2, pulito);
            ps.setString(3, pulito);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ret.add(new Editore(rs.getLong("id"), rs.getString("nome")));
                }
            }

        } catch (SQLException e) {
            System.out.println("[ERROR][SIMILI EDITORE][" + e + "]");
        }
        return ret;
    }

    @Override
    public long addEditore(String nome, List<Long> citta) {

        if (nome == null || nome.isBlank()) {
            return 0;
        }

        long id = inserisci("editore", nome);
        if (id > 0 && citta != null) {
            for (Long cittaId : citta) {
                if (cittaId != null && cittaId > 0) {
                    collegaCitta(id, cittaId);
                }
            }
        }
        return id;
    }

    @Override
    public Map<Citta, Long> getCitta() {

        String query = "SELECT c.id, c.nome, count(ec.editore_id) AS quantita "
                     + "FROM citta c "
                     + "LEFT JOIN editore_citta ec ON ec.citta_id = c.id "
                     + "GROUP BY c.id, c.nome "
                     + "ORDER BY c.nome";

        Map<Citta, Long> ret = new LinkedHashMap<>();

        try (Connection c = connectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ret.put(new Citta(rs.getLong("id"), rs.getString("nome")),
                        rs.getLong("quantita"));
            }

        } catch (SQLException e) {
            System.out.println("[ERROR][ELENCO CITTA][" + e + "]");
        }
        return Collections.unmodifiableMap(ret);
    }

    @Override
    public long addCitta(String nome) {
        return inserisci("citta", nome == null ? null : nome.toUpperCase(Locale.ITALIAN));
    }

    @Override
    public Editore getEditore(long id) {

        String query = "SELECT e.id, e.nome FROM editore e WHERE e.id = ?";
        String sedi  = "SELECT c.id, c.nome FROM editore_citta ec "
                     + "JOIN citta c ON c.id = ec.citta_id "
                     + "WHERE ec.editore_id = ? ORDER BY c.nome";

        try (Connection c = connectionManager.getConnection()) {

            Editore editore;
            try (PreparedStatement ps = c.prepareStatement(query)) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    editore = new Editore(rs.getLong("id"), rs.getString("nome"));
                }
            }

            try (PreparedStatement ps = c.prepareStatement(sedi)) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        editore.getCitta().add(
                                new Citta(rs.getLong("id"), rs.getString("nome")));
                    }
                }
            }
            return editore;

        } catch (SQLException e) {
            System.out.println("[ERROR][LETTURA EDITORE][" + id + "][" + e + "]");
            return null;
        }
    }

    @Override
    public boolean aggiornaEditore(long id, String nome, List<Long> citta) {

        if (id <= 0 || nome == null || nome.isBlank()) {
            return false;
        }

        Connection c = null;
        try {
            c = connectionManager.getConnection();
            c.setAutoCommit(false);

            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE editore SET nome = ? WHERE id = ?")) {
                ps.setString(1, nome.trim());
                ps.setLong(2, id);
                if (ps.executeUpdate() != 1) {
                    c.rollback();
                    return false;
                }
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "DELETE FROM editore_citta WHERE editore_id = ?")) {
                ps.setLong(1, id);
                ps.executeUpdate();
            }

            if (citta != null && !citta.isEmpty()) {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO editore_citta (editore_id, citta_id) VALUES (?, ?) "
                      + "ON CONFLICT DO NOTHING")) {
                    for (Long cittaId : citta) {
                        if (cittaId != null && cittaId > 0) {
                            ps.setLong(1, id);
                            ps.setLong(2, cittaId);
                            ps.addBatch();
                        }
                    }
                    ps.executeBatch();
                }
            }

            c.commit();
            return true;

        } catch (SQLException e) {
            annulla(c);
            System.out.println("[ERROR][AGGIORNA EDITORE][" + id + "][" + e + "]");
            return false;

        } finally {
            chiudiConnessione(c);
        }
    }
    
    private static void annulla(Connection c) {
        if (c == null) {
            return;
        }
        try {
            c.rollback();
        } catch (SQLException e) {
            // la connessione si chiude subito dopo, e con lei la transazione
        }
    }

    private static void chiudiConnessione(Connection c) {
        if (c == null) {
            return;
        }
        try {
            c.setAutoCommit(true);
        } catch (SQLException e) {
            // si sta chiudendo
        }
        try {
            c.close();
        } catch (SQLException e) {
            // si sta chiudendo
        }
    }

    private boolean collegaCitta(long editoreId, long cittaId) {
        if (editoreId <= 0 || cittaId <= 0) {
            return false;
        }
        
        String query = "INSERT INTO editore_citta (editore_id, citta_id) "
                     + "VALUES (?, ?) ON CONFLICT DO NOTHING";
        try (Connection c = connectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(query)) {
            ps.setLong(1, editoreId);
            ps.setLong(2, cittaId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("[ERROR][COLLEGA CITTA][" + e + "]");
            return false;
        }
    }

    @Override
    public long removeCitta(long id) {
        return elimina("citta", id,
                "SELECT count(*) FROM editore_citta WHERE citta_id = ?");
    }

    @Override
    public long removeEditore(long id) {
        return elimina("editore", id,
                "SELECT count(*) FROM documento WHERE editore_id = ?");
    }

    @Override
    public long addCategoria(String nome) {
        return inserisci("categoria", nome);
    }

    @Override
    public long addTipologia(String nome) {
        return inserisci("tipologia", nome);
    }

    private long inserisci(String tabella, String nome) {

        if (nome == null || nome.isBlank()) {
            return 0;
        }
        
        String query = "INSERT INTO " + tabella + " (nome) VALUES (?) "
                     + "ON CONFLICT (nome) DO NOTHING RETURNING id";

        try (Connection c = connectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(query)) {

            ps.setString(1, nome.trim());

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }

        } catch (SQLException e) {
            System.out.println("[ERROR][INSERIMENTO " + tabella.toUpperCase() + "][" + e + "]");
            return ERRORE;
        }
    }

    @Override
    public long removeTag(long id) {
        return elimina("tag", id,
                "SELECT count(*) FROM documento_tag WHERE tag_id = ?");
    }

    @Override
    public long removeCategoria(long id) {
        return elimina("categoria", id,
                "SELECT count(*) FROM documento WHERE categoria_id = ?");
    }

    @Override
    public long removeTipologia(long id) {
        return elimina("tipologia", id,
                "SELECT count(*) FROM documento WHERE tipologia_id = ?");
    }
    
    private long elimina(String tabella, long id, String conteggio) {

        if (id <= 0) {
            return -1;
        }

        try (Connection c = connectionManager.getConnection()) {

            try (PreparedStatement ps = c.prepareStatement(conteggio)) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getLong(1) > 0) {
                        return rs.getLong(1);
                    }
                }
            }

            try (PreparedStatement ps =
                         c.prepareStatement("DELETE FROM " + tabella + " WHERE id = ?")) {
                ps.setLong(1, id);
                return ps.executeUpdate() == 1 ? 0 : -1;
            }

        } catch (SQLException e) {
            System.out.println("[ERROR][ELIMINAZIONE " + tabella.toUpperCase() + "][" + e + "]");
            return -1;
        }
    }
}
