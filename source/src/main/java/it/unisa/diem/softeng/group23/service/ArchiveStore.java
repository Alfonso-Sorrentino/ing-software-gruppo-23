
package it.unisa.diem.softeng.group23.service;

import java.time.LocalDateTime;
import java.util.List;

import it.unisa.diem.softeng.group23.model.Archive;

/**
 * @class ArchiveStore
 * @brief Classe che gestisce l'archivio corrente in memoria, il salvataggio (commit) e le notifiche ai listener.
 * 
 * Mantiene lo stato dell'archivio in memoria, si occupa della sincronizzazione con la persistenza
 * tramite l'ArchiveRepository e notifica i componenti registrati (ArchiveListener) dopo ogni modifica.
 */
public class ArchiveStore
{
    private Archive archive;                    ///< Archivio corrente in memoria
    private ArchiveRepository repository;       ///< Repository per le operazioni di lettura e salvataggio dell'archivio su supporto di memoria
    private List<ArchiveListerner> listeners;   ///< Lista dei componenti registrati per ricevere notifiche dopo una modifica all'archivio
    private LocalDateTime lastSave;             ///< TimeStamp dell'ultimo salvataggio atomico effettuato con successo

    /**
     * @brief Costruttore della classe ArchiveStore.
     * 
     * Inizializza lo store con lo stato dell'archivio, il repository per la persistenza, 
     * la lista di ascoltatori per le notifiche e la data/ora dell'ultimo salvataggio.
     * 
     * @param[in] archive    L'istanza dell'archivio iniziale da gestire in memoria.
     * @param[in] repository Il repository da utilizzare per le operazioni di I/O e persistenza.
     * @param[in] listeners  La lista iniziale dei listener da notificare ad ogni variazione.
     * @param[in] lastSave   La data e l'ora relative all'ultimo salvataggio salvato.
     */
    public ArchiveStore(Archive archive, ArchiveRepository repository, List<ArchiveListerner> listeners,LocalDateTime lastSave)
    {

    }

    /**
     * @brief Restituisce l'istanza dell'archivio corrente gestito in memoria.
     * 
     * @return L'oggetto Archive contenente i dati correnti.
     */
    public Archive getArchive()
    {
        
    }

    /**
     * @brief Restituisce la data e l'ora dell'ultimo salvataggio (commit) dell'archivio.
     * 
     * @return Un oggetto LocalDateTime indicante la marca temporale dell'ultimo salvataggio.
     */
    public LocalDateTime getLastSave()
    {

    }

}
