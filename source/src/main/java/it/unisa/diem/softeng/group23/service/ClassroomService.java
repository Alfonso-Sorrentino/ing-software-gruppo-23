/**
 * @file    ClassroomService.java
 * 
 * @brief   Servizio applicativo per la gestione delle aule
 */

package it.unisa.diem.softeng.group23.service;

import java.time.Clock;
import java.util.List;

import it.unisa.diem.softeng.group23.model.Archive;
import it.unisa.diem.softeng.group23.model.Classroom;
import it.unisa.diem.softeng.group23.exception.ReferentialIntegrityException;


/**
 * @brief Realizza i casi d'uso relativi alle aule
 * 
 * Gestisce la visualizzazione, la ricerca, l'inserimento, la modifica e la
 * cancellazione delle aule. Fa verificare i dati inseriti dal validatore,
 * controlla le regole che richiedono l'archivio (unicità del codice e
 * integrità referenziale).
 * 
 * @see ArchiveStore
 * @see ClassroomValidator
 */
public class ClassroomService 
{
    private final ArchiveStore store;               ///< Accesso all'archivio
    private final ClassroomValidator validator;     ///< Vincoli sui dati del modulo
    private final Clock clock;                      ///< Riferimento temporale sull'istante corrente


    /**
     * @brief         Costruttore della classe
     * 
     * @param[in]     store utilizzato per inizializzare e assegnare l'attributo store
     * @param[in]     validator utilizzato per inizializzare e assegnare l'attributo validator
     * @param[in]     clock utilizzato per inizializzare e assegnare l'attributo clock
     */
    public ClassroomService(Archive store, ClassroomValidator validator, Clock clock){}


    /**
     * @brief   Il metodo si occupa di fornire un elenco di tutte le aule, ordinato secondo il codice dell'aula
     * 
     * @return  Ritorna la lista delle aule
     */
    public List<Classroom> getAll(){}


    /**
     * @brief       Ricerca con i criteri inseriti(come parametri del metodo)
     * 
     * @param[in]   name Parametro nome per la ricerca
     * @param[in]   code Parametro codice per la ricerca
     * @param[in]   minCapacity Parametro capacità minima per la ricerca
     * 
     * @return      Ritorna una lista formata da zero, una o più aulee che rispettano i criteri inseriti come parametri
     */
    public List<Classroom> search(String name, String code, int minCapacity){}


    /**
     * @brief       Il meotodo controlla l'unicità del codice, crea e salva l'aula
     * 
     * @param[in]   input Parametro che contiene i dati dell'aula inseriti
     * 
     * @return      Restituisce l'aula risultante dai dati passati come parametro (input)
     */
    public Classroom add(ClassroomInput input){}


    /**
     * @brief       Il metodo permette di aggiornare, e quindi modificare, un'aula
     * 
     * @param[in]   id Parametro che indica l'identificativo dell'aula da modificare
     * @param[in]   input Parametro che contiene le modifiche da apportare
     * 
     * @return      Ritorna l'aula aggiornata
     */
    public Classroom update(String id, ClassroomInput input){}


    /**
     * @brief       Conta le occorrenze attive in quell'aula
     * 
     * @param[in]   id Parametro che indica l'identificativo dell'aula in cui contare le occorrenze
     * 
     * @return      Ritorna quante occorrenze attive contiene l'aula
     */
    public int countActiveBookings(String id){}


    /**
     * @brief       Cancella l'aula e le sue prenotazioni concluse
     * 
     * @param[in]   id Parametro che indica l'identificativo dell'aula da cancellare
     * 
     * @throws      ReferentialIntegrityException se l'aula ha almeno una prenotazione attiva: l'eccezione riporta il numero di 
     *              prenotazioni attive e l'archivio non viene modificato
     * 
     * @return      true se l'operazione è andata a buon fine
     */
    public boolean delete(String id) throws ReferentialIntegrityException{}


    /**
     * @brief       Il metodo controlla se un codice è gia assegnato a un'altra aula
     * 
     * @param[in]   code Codice da verificare
     * @param[in]   excludedId Identificativo dell'aula da escludere dal controllo
     * 
     * @return      true se esiste un'aula diversa da excludedId con lo stesso codice, false altrimenti
     */
    private boolean isCodeInUse(String code, String excludedId){}
}