/**
 * @file ArchiveStore.java
 * @brief Archivio corrente in memoria, con salvataggio atomico e notifica delle modifiche
 */

package it.unisa.diem.softeng.group23.service;

import it.unisa.diem.softeng.group23.model.Archive;
import it.unisa.diem.softeng.group23.persistence.ArchiveRepository;
import it.unisa.diem.softeng.group23.exception.PersistenceException;

import java.util.List;
import java.util.ArrayList;
import java.util.function.Consumer;
import java.time.Clock;
import java.time.LocalDateTime;

/**
 * @class ArchiveStore
 * @brief Gestisce l'archivio corrente in memoria, il suo salvataggio atomico e la notifica delle modifiche
 * 
 * È l'unico punto di modifica dell'archivio: `commit()` applica la modifica, salva l'archivio
 * tramite `ArchiveRepository` e notifica gli `ArchiveListener` registrati, come operazione atomica.
 * Se il salvataggio fallisce lo stato in memoria è ripristinato e l'archivio su disco resta intatto.
 * Dopo ogni modifica riuscita l'ora dell'ultimo salvataggio è aggiornata.
 * I servizi leggono i dati tramite `getArchive()` e li modificano solo tramite `commit()`.
 * 
 * @see Archive
 * @see ArchiveRepository
 * @see ArchiveListener
 */
public class ArchiveStore
{
    private Archive archive;                            ///< Archivio corrente in memoria
    private LocalDateTime lastSave;                     ///< Data e ora dell'ultimo salvataggio riuscito
    private final ArchiveRepository repository;         ///< Repository per le operazioni di lettura e salvataggio dell'archivio su supporto di memoria
    private final List<ArchiveListener> listeners;      ///< Componenti da notificare dopo ogni modifica riuscita dell'archivio
    private final Clock clock;                          ///< Riferimento temporale sull'istante corrente

    /**
     * @brief Crea un nuovo gestore dell'archivio in memoria
     * 
     * Non ci sono listener registrati e l'ora dell'ultimo salvataggio non è impostata.
     * 
     * @throws IllegalArgumentException Se almeno uno dei parametri forniti vale `null`
     * 
     * @param[in] archive     Archivio iniziale da gestire in memoria
     * @param[in] repository  Repository da utilizzare per le operazioni di I/O e persistenza sull'archivio
     * @param[in] clock       Riferimento temporale da cui ricavare data e ora correnti
     */
    public ArchiveStore(Archive archive, ArchiveRepository repository, Clock clock)
    {
        if(archive == null || repository == null || clock == null)
            throw new IllegalArgumentException("ArchiveStore dependencies cannot be null");

        this.archive = archive;
        this.lastSave = null;
        this.repository = repository;
        this.listeners = new ArrayList<>();
        this.clock = clock;
    }


    /*------------------GETTER------------------*/


    /**
     * @brief Restituisce l'archivio corrente
     * 
     * Viene restituito l'archivio vero e proprio, non una copia.
     * Deve essere utilizzato solo per operazioni di lettura in quanto le modifiche 
     * effettuate fuori dal `commit()` non vengono salvate e non vengono notificate.
     * 
     * @return Archivio in memoria
     */
    public Archive getArchive()
    {
        return archive;
    }

    /**
     * @brief Restituisce la data e l'ora dell'ultimo salvataggio riuscito
     * @return Data e ora dell'ultimo salvataggio. `null` se non ne è ancora stato effettuato uno
     */
    public LocalDateTime getLastSave()
    {
        return lastSave;
    }


    /*------------------METHODS------------------*/


    /**
     * @brief Applica una modifica all'archivio, lo salva e notifica i listener come un'unica operazione
     *
     * Conserva una copia dello stato corrente con `Archive.copy()`, applica la modifica in memoria e salva 
     * l'archivio con `ArchiveRepository.save()` in maniera atomica. 
     * Se la scrittura o lo spostamento falliscono, elimina il file temporaneo, ripristina lo stato in
     * memoria dalla copia e solleva `PersistenceException`. In questo modo l'archivio su disco resta intatto.
     * Se l'aggiornamento del file ha successo, aggiorna l'ora dell'ultimo salvataggio e chiama `archiveChanged()` 
     * su ogni listener.
     *
     * I servizi completano i controlli di dominio prima di invocarlo, quindi la modifica non genera errori di dominio.
     * 
     * @param[in] change  Modifica da applicare all'archivio
     * 
     * @throws IllegalArgumentException Se il parametro fornito vale `null`
     * @throws PersistenceException Se il salvataggio dell'archivio fallisce
     */
    public void commit(Consumer<Archive> change) throws PersistenceException
    {
        if(change == null)
            throw new IllegalArgumentException("Archive change cannot be null");

        Archive snapshot = archive.copy();
        change.accept(archive);

        try
        {
            repository.save(archive);
        }
        catch(PersistenceException exception)
        {
            archive = snapshot;
            throw exception;
        }

        lastSave = LocalDateTime.now(clock);

        for(ArchiveListener listener : listeners)
            listener.archiveChanged(lastSave);
    }

    /**
     * @brief Registra un componente da notificare dopo ogni modifica riuscita dell'archivio
     * 
     * @param[in] listener Componente da notificare
     * 
     * @throws IllegalArgumentException Se il parametro fornito vale `null`
     */
    public void addListener(ArchiveListener listener)
    {
        if(listener == null)
            throw new IllegalArgumentException("Archive listener cannot be null");

        listeners.add(listener);
    }
}