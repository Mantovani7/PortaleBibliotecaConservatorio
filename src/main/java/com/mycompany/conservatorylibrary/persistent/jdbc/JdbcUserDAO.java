package com.mycompany.conservatorylibrary.persistent.jdbc;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.mycompany.conservatorylibrary.model.Role;
import com.mycompany.conservatorylibrary.model.User;
import com.mycompany.conservatorylibrary.persistent.ConnectionManager;
import com.mycompany.conservatorylibrary.persistent.dao.UserDAO;
import com.mycompany.conservatorylibrary.persistent.dao.UserDAO.Esito;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JdbcUserDAO extends AbstractJdbcDAO implements UserDAO {

    private static final int BCRYPT_COST = 12;
    private static final String DUMMY_HASH = BCrypt.withDefaults().hashToString(BCRYPT_COST, "utente-inesistente".toCharArray());
    private static final int TEMPORARY_PASSWORD_LENGTH = 16;
    public static final int LUNGHEZZA_MINIMA = 8;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final char[] ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789".toCharArray();

    public JdbcUserDAO(ConnectionManager connectionManager) {
        super(connectionManager);
    }
    
    @Override
    public User login(String username, String password) {
        if (username == null || username.isBlank() || password == null) {
            return null;
        }

        String query = "SELECT u.id, u.password, u.ruolo, u.\"new\", p.nome, p.cognome "
                     + "FROM utente u "
                     + "JOIN persona p ON p.id = u.persona_id "
                     + "WHERE u.\"user\" = ?";

        try (Connection c = connectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(query)) {

            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    BCrypt.verifyer().verify(password.toCharArray(), DUMMY_HASH);
                    return null;
                }

                if (!BCrypt.verifyer().verify(password.toCharArray(),
                                              rs.getString("password")).verified) {
                    return null;
                }

                return readUser(rs);
            }

        } catch (SQLException e) {
            System.out.println("[ERROR][LOGIN][" + e + "]");
            return null;
        }
    }
    
    @Override
    public Esito creaUtente(long personaId, String nome, String cognome,
                            String username, Role ruolo) {

        if (username == null || username.isBlank() || ruolo == null) {
            return Esito.fallito(Esito.Stato.DATI_MANCANTI);
        }
        if (personaId <= 0 && (nome == null || nome.isBlank()
                            || cognome == null || cognome.isBlank())) {
            return Esito.fallito(Esito.Stato.DATI_MANCANTI);
        }

        String password = generateTemporaryPassword();

        Connection c = null;
        try {
            c = connectionManager.getConnection();
            c.setAutoCommit(false);

            long persona = personaId;

            if (persona > 0) {
                if (!esiste(c, persona)) {
                    c.rollback();
                    return Esito.fallito(Esito.Stato.DATI_MANCANTI);
                }
                if (haAccount(c, persona)) {
                    c.rollback();
                    return Esito.fallito(Esito.Stato.PERSONA_GIA_COLLEGATA);
                }
            } else {
                persona = creaPersona(c, nome, cognome);
                if (persona == 0) {
                    c.rollback();
                    return Esito.fallito(Esito.Stato.ERRORE);
                }
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO utente (persona_id, \"user\", password, ruolo, \"new\") "
                  + "VALUES (?, ?, ?, ?, TRUE)")) {

                ps.setLong(1, persona);
                ps.setString(2, username.trim());
                ps.setString(3, hash(password));
                ps.setInt(4, ruolo.getCode());

                if (ps.executeUpdate() != 1) {
                    c.rollback();
                    return Esito.fallito(Esito.Stato.ERRORE);
                }
            }

            c.commit();
            return Esito.creato(password);   // unico momento in cui esiste in chiaro

        } catch (SQLException e) {
            rollback(c);
            
            if ("23505".equals(e.getSQLState())) {
                return Esito.fallito(Esito.Stato.NOME_UTENTE_PRESO);
            }
            System.out.println("[ERROR][CREAZIONE UTENTE][" + e + "]");
            return Esito.fallito(Esito.Stato.ERRORE);

        } finally {
            close(c);
        }
    }

    private static long creaPersona(Connection c, String nome, String cognome)
            throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO persona (nome, cognome) VALUES (?, ?) RETURNING id")) {
            ps.setString(1, nome.trim());
            ps.setString(2, cognome.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        }
    }

    private static boolean esiste(Connection c, long personaId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM persona WHERE id = ?")) {
            ps.setLong(1, personaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static boolean haAccount(Connection c, long personaId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM utente WHERE persona_id = ?")) {
            ps.setLong(1, personaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public boolean isNewUser(long userId) {
        String query = "SELECT \"new\" FROM utente WHERE id = ?";

        try (Connection c = connectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(query)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean("new");
            }

        } catch (SQLException e) {
            System.out.println("[ERROR][STATO UTENTE][" + e + "]");
            return false;
        }
    }

    @Override
    public boolean changePassword(long userId, String vecchia, String nuova) {

        if (nuova == null || nuova.length() < LUNGHEZZA_MINIMA) {
            return false;
        }
        if (!verificaVecchia(userId, vecchia)) {
            return false;
        }

        String query = "UPDATE utente SET password = ?, \"new\" = FALSE WHERE id = ?";

        try (Connection c = connectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(query)) {

            ps.setString(1, hash(nuova));
            ps.setLong(2, userId);
            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("[ERROR][CAMBIO PASSWORD][" + e + "]");
            return false;
        }
    }

    private boolean verificaVecchia(long userId, String password) {

        if (password == null) {
            return false;
        }

        String query = "SELECT password FROM utente WHERE id = ?";

        try (Connection c = connectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(query)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                    && BCrypt.verifyer().verify(password.toCharArray(), rs.getString("password")).verified;
            }

        } catch (SQLException e) {
            System.out.println("[ERROR][VERIFICA PASSWORD][" + e + "]");
            return false;
        }
    }

    private static User readUser(ResultSet rs) throws SQLException {
        return new User(rs.getLong("id"),
                        rs.getString("nome"),
                        rs.getString("cognome"),
                        readRole(rs.getInt("ruolo")),
                        rs.getBoolean("new"));
    }

    private static Role readRole(int code) {
        return code == Role.ADMIN.getCode() ? Role.ADMIN : Role.LIBRARIAN;
    }

    private static String hash(String password) {
        return BCrypt.withDefaults().hashToString(BCRYPT_COST, password.toCharArray());
    }

    private static String generateTemporaryPassword() {
        StringBuilder password = new StringBuilder(TEMPORARY_PASSWORD_LENGTH);
        for (int i = 0; i < TEMPORARY_PASSWORD_LENGTH; i++) {
            password.append(ALPHABET[SECURE_RANDOM.nextInt(ALPHABET.length)]);
        }
        return password.toString();
    }

    private static void rollback(Connection c) {
        if (c == null) return;
        try {
            c.rollback();
        } catch (SQLException e) {
            System.out.println("[ERROR][ROLLBACK][" + e + "]");
        }
    }

    private static void close(Connection c) {
        if (c == null) return;
        try {
            c.setAutoCommit(true);
            c.close();
        } catch (SQLException e) {
            System.out.println("[ERROR][CHIUSURA][" + e + "]");
        }
    }
}
