/**
 * @file JsonArchiveRepository.java
 * @brief Realizzazione di ArchiveRepository su file JSON locale
 */

package it.unisa.diem.softeng.group23.persistence;

import it.unisa.diem.softeng.group23.exception.PersistenceException;
import it.unisa.diem.softeng.group23.model.Archive;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.google.gson.*;

/**
 * @class JsonArchiveRepository
 * @brief Carica e salva l'archivio in un file JSON tramite la libreria Gson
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
 * Le date e gli orari sono scritti e letti tramite gli adattatori del metodo privato `register`.
 *
 * @see ArchiveRepository
 * @see Archive
 */
public class JsonArchiveRepository implements ArchiveRepository
{
    private final Path path;    ///< Percorso del file JSON che contiene l'archivio
    private final Gson gson;    ///< Convertitore tra oggetti Java e JSON, configurato con gli adattatori per java.time

    /**
     * @brief Crea il repository che legge e scrive l'archivio nel file JSON indicato
     * 
     * Il file non è letto né creato: lo sarà alla prima chiamata di `load()` o `save()`.
     * 
     * @param[in] path Percorso del file JSON dell'archivio
     */
    public JsonArchiveRepository(Path path)
    {
        if(path == null)
            throw new IllegalArgumentException("JSON Archive Repository dependencie cannot be null");

        this.path = path;
        this.gson = JsonArchiveRepository.register(new GsonBuilder()).setPrettyPrinting().create();
    }


    /**
     * @brief Restituisce il percorso del file in cui è memorizzato l'archivio
     * @return Percorso del file JSON dell'archivio.
     */
    @Override
    public Path getLocation()
    {
        return path;
    }

    /**
     * @brief Carica l'archivio dal file JSON
     *
     * @throws PersistenceException Se il file esiste ma non può essere letto o interpretato. Il file originale è conservato in una copia di backup
     * 
     * @return L'archivio letto dal file oppure un archivio vuoto se il file non esiste
     */
    @Override
    public Archive load() throws PersistenceException
    {
        if(Files.notExists(path))
            return new Archive();

        try
        {
            Archive archive = gson.fromJson(Files.readString(path), Archive.class);

            if(archive == null || archive.getClassrooms() == null || archive.getClassrooms().contains(null) || archive.getLecturers() == null || archive.getLecturers().contains(null) || archive.getBookings() == null || archive.getBookings().contains(null))
                throw new JsonParseException("Archivio incompleto o corrotto");

            return archive;
        }
        catch(IOException | RuntimeException e)
        {
            Path backup = backupCorruptedFile();

            if(backup == null)
                throw new PersistenceException("Il file dell'archivio è illeggibile e non è stato possibile salvarne una copia", e);

            throw new PersistenceException("Il file dell'archivio è illeggibile. Ne è stata salvata una copia in " + backup, e);
        }
    }

    /**
     * @brief Salva l'archivio nel file JSON in modo atomico
     * 
     * Scrive l'archivio su un file temporaneo nella stessa cartella e lo sostituisce
     * al file originale con uno spostamento atomico.
     * Se la cartella del file non esiste ancora, viene creata.
     *
     * @param[in] archive Archivio da salvare
     *
     * @throws PersistenceException Se la scrittura del file temporaneo o lo spostamento falliscono. Il file originale non viene modificato.
     */
    @Override
    public void save(Archive archive) throws PersistenceException
    {
        Path temp = path.resolveSibling(path.getFileName() + ".tmp");

        try
        {
            Path folder = path.toAbsolutePath().getParent();
            if(folder != null)
                Files.createDirectories(folder);

            Files.writeString(temp, gson.toJson(archive));
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        }
        catch(IOException e)
        {
            try
            {
                Files.deleteIfExists(temp);
            }
            catch(IOException ignored)
            {
                // Il file temporaneo non è stato creato o non si può eliminare: l'errore da segnalare resta quello originale
            }

            throw new PersistenceException("Impossibile salvare l'archivio in " + path, e);
        }
    }

    /**
     * @brief Salva una copia del file dell'archivio danneggiato
     * 
     * È invocato da `load()` quando il file esiste ma è illeggibile o incoerente,
     * prima di segnalare l'errore, in modo che il contenuto originale non vada perso.
     * La copia è nella stessa cartella e il suo nome contiene data e ora, ad esempio
     * `archive.json.backup-15-12-2026_09-30-00`.
     * 
     * @return Percorso della copia di backup creata, oppure `null` se la copia non è riuscita.
     */
    private Path backupCorruptedFile()
    {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy_HH-mm-ss"));
        Path backup = path.resolveSibling(path.getFileName() + ".backup-" + timestamp);

        try
        {
            Files.copy(path, backup);
            return backup;
        }
        catch(IOException e)
        {
            return null;
        }
    }

    /**
     * @brief Metodo privato che registra sul builder gli adattatori per LocalDate, LocalTime e LocalDateTime.
     * 
     * @param[in] builder Builder di Gson su cui registrare gli adattatori
     * 
     * @return Builder aggiornato con gli adattatori registrati
     */
    private static GsonBuilder register(GsonBuilder builder)
    {
        return builder
            .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (src, type, ctx) -> new JsonPrimitive(src.toString()))
            .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, type, ctx) -> LocalDate.parse(json.getAsString()))
            .registerTypeAdapter(LocalTime.class, (JsonSerializer<LocalTime>) (src, type, ctx) -> new JsonPrimitive(src.toString()))
            .registerTypeAdapter(LocalTime.class, (JsonDeserializer<LocalTime>) (json, type, ctx) -> LocalTime.parse(json.getAsString()))
            .registerTypeAdapter(LocalDateTime.class, (JsonSerializer<LocalDateTime>) (src, type, ctx) -> new JsonPrimitive(src.toString()))
            .registerTypeAdapter(LocalDateTime.class, (JsonDeserializer<LocalDateTime>) (json, type, ctx) -> LocalDateTime.parse(json.getAsString()));
    }
}