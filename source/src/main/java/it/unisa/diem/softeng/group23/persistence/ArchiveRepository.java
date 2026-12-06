/**
 * @file ArchiveRepository.java
 * @brief Interfaccia per il caricamento e il salvataggio dell'archivio
 */

package it.unisa.diem.softeng.group23.persistence;

import it.unisa.diem.softeng.group23.exception.PersistenceException;
import it.unisa.diem.softeng.group23.model.Archive;
import it.unisa.diem.softeng.group23.service.ArchiveStore;

import java.nio.file.Path;

/**
 * @interface ArchiveRepository 
 * @brief Definisce le operazioni di persistenza richieste da ArchiveStore.
 *
 * Separa la logica applicativa dal formato e dal supporto di memorizzazione: il package service dipende 
 * solo da questa interfaccia, mentre la realizzazione concreta può essere sostituita,senza modificare i servizi.
 *
 * Il caricamento avviene all'avvio dell'applicazione. Il salvataggio viene invocato da
 * `ArchiveStore.commit()` a ogni modifica e deve essere atomico: in caso di errore i dati
 * già salvati restano intatti.
 *
 * @see JsonArchiveRepository
 * @see ArchiveStore
 */
public interface ArchiveRepository
{
    /**
     * @brief Carica l'archivio dal supporto di memorizzazione.
     *
     * @throws PersistenceException Se l'archivio esiste ma non può essere letto.
     * 
     * @return L'archivio caricato o un archivio vuoto se non esiste ancora.
     */
    Archive load() throws PersistenceException;

    /**
     * @brief Salva l'archivio sul supporto di memorizzazione
     *
     * @param[in] archive Archivio da salvare.
     *
     * @throws PersistenceException Se il salvataggio fallisce, i dati precedentemente salvati non vengono modificati
     */
    void save(Archive archive) throws PersistenceException;

    /**
     * @brief   Restituisce la posizione in cui è memorizzato l'archivio
     * @return  Percorso dell'archivio
     */
    Path getLocation();
}