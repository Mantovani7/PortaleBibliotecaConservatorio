package com.mycompany.conservatorylibrary.persistent.dao;

import com.mycompany.conservatorylibrary.model.Role;
import com.mycompany.conservatorylibrary.model.User;

// Gli utenti del sistema: accesso e creazione
public interface UserDAO {

    // Verifica le credenziali. Restituisce l'utente, oppure null se non corrispondono
    User login(String username, String password);

    // Crea un utente
    Esito creaUtente(long personaId, String nome, String cognome, String username, Role ruolo);

    // Esito della creazione di un utente
    final class Esito {

        public enum Stato {
            CREATO,
            DATI_MANCANTI,
            NOME_UTENTE_PRESO,
            PERSONA_GIA_COLLEGATA,
            ERRORE
        }

        private final Stato stato;
        private final String password;

        private Esito(Stato stato, String password) {
            this.stato = stato;
            this.password = password;
        }

        public static Esito creato(String password) {
            return new Esito(Stato.CREATO, password);
        }

        public static Esito fallito(Stato stato) {
            return new Esito(stato, null);
        }

        public Stato getStato() {
            return stato;
        }

        // La password in chiaro, solo quando l'utente è appena stato creato
        public String getPassword() {
            return password;
        }

        public boolean riuscito() {
            return stato == Stato.CREATO;
        }
    }

    // Controllo se l'ìutente è nuovo
    boolean isNewUser(long userId);

    // Sostituisce la password, dopo aver verificato quella vecchia
    boolean changePassword(long userId, String vecchia, String nuova);
}
