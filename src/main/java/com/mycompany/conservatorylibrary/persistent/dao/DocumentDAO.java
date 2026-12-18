package com.mycompany.conservatorylibrary.persistent.dao;

import com.mycompany.conservatorylibrary.model.DocumentoDettagliato;
import com.mycompany.conservatorylibrary.model.NuovoDocumento;

public interface DocumentDAO {

    // Il documento completo, oppure null se quell'id non esiste
    DocumentoDettagliato dettaglio(long id);

    // L'id del documento con questo ISBN, oppure 0
    long idDaIsbn(String isbn);

    // Cancella il documento e tutto quello che gli appartiene
    long elimina(long id);

    // Scrive un nuovo documento
    long inserisci(NuovoDocumento bozza);

    // Restituisce i dati del documento come bozza da modificare
    NuovoDocumento bozza(long id);

    // Aggiorna un documento
    long aggiorna(NuovoDocumento bozza);

    // Restituito dalle scritture fallite per un guasto
    long ERRORE = -1;
}
