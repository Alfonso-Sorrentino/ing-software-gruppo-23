/**
 * @file JsonArchiveRepository.java
 * @brief Realizzazione di ArchiveRepository su file JSON locale
 */

package it.unisa.diem.softeng.group23.persistence;

import it.unisa.diem.softeng.group23.exception.PersistenceException;
import it.unisa.diem.softeng.group23.model.Archive;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Path;

/**
 * @class JsonArchiveRepository
 * @brief   Carica e salva l'archivio in un file JSON tramite la libreria Gson
 *
 * Il salvataggio scrive l'archivio su un file temporaneo nella stessa cartella e lo sostituisce al 
 * file originale con uno spostamento atomico, così il file non resta mai scritto a metà. 
 * Se la scrittura o lo spostamento falliscono, il file temporaneo è eliminato, il file originale resta 
 * intatto e il chiamante riceve una `PersistenceException`.
 *
 * Al caricamento, se il file non esiste è restituito un archivio vuoto.
 * Se è illeggibile o incoerente ne è salvata una copia di backup prima di segnalare l'errore 
 * con una `PersistenceException`, così il file originale non va perso.
 *
 * Le date e gli orari sono scritti e letti tramite gli adattatori di `JavaTimeAdapters`.
 *
 * @see     ArchiveRepository
 * @see     Archive
 * @see     JavaTimeAdapters
 */
public class JsonArchiveRepository implements ArchiveRepository
{
    private final Path path;    ///< Percorso del file JSON che contiene l'archivio
    private final Gson gson;    ///< Convertitore tra oggetti Java e JSON, configurato con gli adattatori per java.time

    /**
     * @brief Crea il repository che legge e scrive l'archivio nel file JSON indicato
     * @param[in] path Percorso del file JSON dell'archivio
     */
    public JsonArchiveRepository(Path path)
    {
        throw new UnsupportedOperationException("Da implementare");
    }


    /**
     * @brief Carica l'archivio dal file JSON.
     *
     * @throws PersistenceException Se il file esiste ma non può essere letto o interpretato. Il file originale è conservato in una copia di backup
     * 
     * @return L'archivio letto dal file oppure un archivio vuoto se il file non esiste
     */
    @Override
    public Archive load() throws PersistenceException
    {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Salva l'archivio nel file JSON in modo atomico
     * 
     * Scrive l'archivio su un file temporaneo nella stessa cartella e lo sostituisce
     * al file originale con uno spostamento atomico.
     *
     * @param[in] archive Archivio da salvare
     *
     * @throws PersistenceException Se la scrittura del file temporaneo o lo spostamento falliscono. Il file originale non viene modificato.
     */
    @Override
    public void save(Archive archive) throws PersistenceException
    {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Restituisce il percorso del file in cui è memorizzato l'archivio
     * @return Percorso del file JSON dell'archivio.
     */
    @Override
    public Path getLocation()
    {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Salva una copia del file dell'archivio danneggiato
     * 
     * È invocato da `load()` quando il file esiste ma è illeggibile o incoerente,
     * prima di segnalare l'errore, in modo che il contenuto originale non vada perso.
     * 
     * @return Percorso della copia di backup creata.
     */
    private Path backupCorruptedFile()
    {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}