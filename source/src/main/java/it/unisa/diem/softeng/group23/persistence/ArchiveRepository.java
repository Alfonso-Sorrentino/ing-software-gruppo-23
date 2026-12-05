/**
 * @file        ArchiveRepository.java
 *
 * @brief       Interfaccia per il caricamento e il salvataggio dell'archivio.
 */

package it.unisa.diem.softeng.group23.persistence;

import it.unisa.diem.softeng.group23.exception.PersistenceException;
import it.unisa.diem.softeng.group23.model.Archive;
import java.nio.file.Path;

/**
 * @interface   ArchiveRepository
 * 
 * @brief       Definisce le operazioni di persistenza richieste da ArchiveStore.
 *
 * Separa la logica applicativa dal formato e dal supporto di memorizzazione:
 * il package service dipende solo da questa interfaccia, mentre la
 * realizzazione concreta può essere sostituita, ad esempio nei test,
 * senza modificare i servizi.
 *
 * @see     JsonArchiveRepository
 */
public interface ArchiveRepository
{
    /**
     * @brief   Carica l'archivio dal supporto di memorizzazione.
     *
     * @return  L'archivio caricato, oppure un archivio vuoto se non esiste ancora.
     *
     * @throws  PersistenceException se l'archivio esiste ma non può essere letto.
     */
    Archive load() throws PersistenceException;

    /**
     * @brief       Salva l'archivio sul supporto di memorizzazione.
     *
     * @param[in]   archive Archivio da salvare.
     *
     * @throws      PersistenceException se il salvataggio fallisce; i dati
     *              precedentemente salvati non vengono modificati.
     */
    void save(Archive archive) throws PersistenceException;

    /**
     * @brief   Restituisce la posizione in cui è memorizzato l'archivio.
     *
     * @return  Percorso dell'archivio.
     */
    Path getLocation();
}