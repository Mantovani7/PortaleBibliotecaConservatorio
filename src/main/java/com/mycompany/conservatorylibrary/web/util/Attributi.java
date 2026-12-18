package com.mycompany.conservatorylibrary.web.util;

public final class Attributi {

    private Attributi() {
    }

    // Oggetti condivisi
    public static final String DAO_FACTORY = "daoFactory";

    // Liste di riferimento nel CONTESTO
    public static final String CATEGORIE = "categorie";
    public static final String TAG = "tag";

    public static final String SH = "sh";
    public static final String TIPOLOGIE = "tipologie";
    public static final String EDITORI = "editori";
    public static final String CITTA = "citta";

    // Barra di ricerca
    public static final String SEARCH_BAR = "testo";
    public static final String ANNO_DA = "annoDa";
    public static final String ANNO_A = "annoA";
    public static final String ORDINE = "ordine";

    // Attributi per la pagina di richiesta
    public static final String RISULTATI = "risultati";
    public static final String TOTALE = "totale";
    public static final String PAGINA = "pagina";
    public static final String PAGINE = "pagine";
    public static final String TITOLO_PAGINA = "titoloPagina";

    // Scheda del documento
    public static final String ID = "id"; // parametro dell'URL
    public static final String ISBN = "isbn"; // parametro dell'URL, scorciatoia
    public static final String DOCUMENTO = "documento"; // il DocumentoDettagliato
    public static final String COPERTINA = "copertina"; // indirizzo dell'immagine

    // Accesso
    public static final String ERRORE = "errore"; // credenziali non valide
    public static final String UTENTE = "utente"; // in SESSIONE, dopo il login

    // Fine della sessione
    public static final String USCITA_VOLONTARIA = "uscitaVolontaria";

    // Campi del modulo di accesso
    public static final String USERNAME = "username";
    public static final String PASSWORD = "password";

    // Voci di vocabolario (tag, categoria, tipologia)
    public static final String TIPO = "tipo";
    public static final String NOME = "nome";
    public static final String COGNOME = "cognome";
    public static final String PERSONE = "persone"; 
    public static final String ICONA = "icona";
    public static final String CITTA_ID = "cittaId";
    public static final String CITTA_NUOVA = "cittaNuova";
    public static final String MODIFICA = "modifica";
    public static final String AVVISO = "avviso";
    public static final String AVVISO_OK = "avvisoOk";
    public static final String AZIONE = "azione";

    // Il controllo sui doppioni degli editori
    public static final String SIMILI = "simili"; // gli editori somiglianti
    public static final String PROPOSTO = "proposto"; // il nome che si voleva aggiungere
    public static final String PROPOSTO_2 = "proposto2"; // il cognome, per le persone
    public static final String CONFERMA = "conferma"; // "si" = aggiungi lo stesso

    // Cambio password
    public static final String PASSWORD_ATTUALE = "attuale";
    public static final String PASSWORD_NUOVA = "nuova";
    public static final String PASSWORD_CONFERMA = "conferma";
    public static final String OBBLIGATORIO = "obbligatorio";   // primo accesso

    // I  valori dell'enum Role, per la tendina
    public static final String RUOLI_UTENTE = "ruoliUtente";

    public static final String RUOLO_UTENTE = "ruoloUtente";

    // La password appena generata, e a chi appartiene
    public static final String PASSWORD_GENERATA = "passwordGenerata";
    public static final String UTENTE_CREATO = "utenteCreato";

   // Inserimento di un documento
    public static final String SCHEDA = "scheda"; // cosa sanno i cataloghi
    public static final String NON_TROVATO = "nonTrovato"; // nessuno conosce l'ISBN
    public static final String RUOLI = "ruoli"; // i valori dell'enum Ruolo
    public static final String LIVELLI = "livelli";
    public static final String VALORI_EBP = "valoriEbp";
    public static final String LIVELLO_SCELTO = "livelloScelto";
    public static final String EBP_SCELTO = "ebpScelto";

    public static final String TITOLO = "titolo";
    public static final String ANNO = "anno";
    public static final String LINGUA = "lingua";
    public static final String N_PAGINE = "nPagine";
    public static final String LIVELLO = "livello";
    public static final String LINK = "link";
    public static final String ABSTRACT = "abstract";
    public static final String INDICE = "indice";
    public static final String NOTE = "note";
    public static final String EBP = "ebp";
    public static final String TIPOLOGIA = "tipologia";
    public static final String CATEGORIA = "categoria";
    public static final String EDITORE = "editore";
    public static final String EDITORE_NUOVO = "editoreNuovo";
    public static final String PERSONA_ID = "personaId";
    public static final String TAG_ID = "tagId";
    public static final String TAG_NUOVO = "tagNuovo";
    public static final String SH_ID = "shId";
    public static final String SH_NUOVO = "shNuovo";

    // Righe del blocco delle parole chiave
    public static final String RIGHE_TAG = "righeTag";
    public static final String RIGHE_SH = "righeSh";
    public static final String RUOLO = "ruolo";
    public static final String COLLOCAZIONE = "collocazione";

    // L'id della copia a cui appartiene la riga
    public static final String COPIA_ID = "copiaId";

    public static final String DISPONIBILE = "disponibile";

    // Il documento che si sta modificando, letto dall'archivio
    public static final String BOZZA = "bozza";
    public static final String COPIE = "copie";
    public static final String RIGHE = "righe";

    // Gli id  nelle tendine
    public static final String ID_TIPOLOGIA = "idTipologia";
    public static final String ID_CATEGORIA = "idCategoria";
    public static final String ID_CITTA = "idCitta";
    public static final String ID_EDITORE = "idEditore";

    // Le righe del registro modifica
    public static final String MODIFICHE = "modifiche";

    // Le righe del registro degli accessi
    public static final String ACCESSI = "accessi";

    // Ordinamento
    public static final String COLONNA = "colonna";
    public static final String VERSO = "verso";
    public static final String CRESCENTE = "crescente";
}
