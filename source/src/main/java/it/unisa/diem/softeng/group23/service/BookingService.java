/**
 * @file ClassroomSercive.java
 * 
 * @brief Servizio che permette di effettuare le prenotazioni
 */

package it.unisa.diem.softeng.group23.service;

import java.time.Clock;
import java.time.LocalTime;
import java.time.LocalDate;
import java.util.List;

import javax.naming.OperationNotSupportedException;

import it.unisa.diem.softeng.group23.model.Booking;
import it.unisa.diem.softeng.group23.model.Classroom;
import it.unisa.diem.softeng.group23.validator.Bookingvalidator;
import it.unisa.diem.softeng.group23.exceptions.ValidationException;
import it.unisa.diem.softeng.group23.exceptions.PersistanceException;
import it.unisa.diem.softeng.group23.exceptions.ConflictException;


/**
 * @class BookingService
 * 
 * @brief Gestisce ricerca, inserimento modifica e cancellazione delle prenotazioni
 * 
 * Il servizio si occupa di applicare le regole di validazione dei dati che richiedono l'intero archivo,
 * inoltre si occupa della validazione dei dati delle prenotazioni, si occupa di controllare  e 
 * generare la ricorrenza, e di controllare se le/a prenotazioni/e va in conflitto con le prenotazioni esistenti
 * 
 * L'ora attuale è letta mediate un oggetto Clock passato alla classe, in modo da poter avere test riproducibili
 * 
 * @see ArchiveStore
 * @see ConflictChecker
 * @see RecurrenceGenerator
 */
public class BookingService {

    private ArchiveStore store;             ///< Archivio corrente, l'unico punto di lettura dei dati
    private BookingValidator validator;     ///< Validatore dei dati inseriti nel modulo di prenotazione
    private ConflictChecker checker;        ///< Oggetto per la rilevazione delle sovrapposizioni per aula e per docente
    private RecurrenceGenerator generator;  ///< Componente che genera le occorrenze settimanali di una serie
    private Clock clock;                    ///< Orologio usato per ricavare il momento corrente.

    /**
     * @brief Crea il servizio di gestione delle prenotazioni.
     * 
     * @param[in] store         Archivio corrente su cui leggere e applicare le modifiche
     * @param[in] validator     Valodatore delle rihieste di prenotazione
     * @param[in] checker       Componente per il controllo dei conflitti
     * @param[in] generator     Generatore delle occorrenze delle prenotazioni ricorrenti
     * @param[in] clock         Orologio da cui ricavare data e ora correnti
     * 
     * @throws NullPointerException se uno dei parametri è null
     */
    public BookingService(ArchiveStore store, BookingValidator validator, ConflictChecker checker, RecurrenceGenerator generator, Clock clock)
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce tutte le prenotazioni dell'archivio
     * 
     * @return Lista non modificabile delle prenotazioni, ordinata per data e ora di inizio, può essere vuota se non sono presenti prenotazioni
     */
    public List<Booking> getAll()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restutuisce le prenotazioni di un aula
     * 
     * @param[in] id identificativo dell'aula
     * 
     * @return Lista delle prenotazioni dell'aula, ordinate per data e ora di inizio, può essere vuota
     * 
     */
    public List<Booking> filterByClassroom(String id)
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce le prenotazioni di un docente
     * 
     * @param[in] id Identificativo interno del docente
     * 
     * @return Lista delle prenotazioni del docente, ordinata per data e ora, può essere vuota
     */
    public List<Booking> filterByLecturer(String id)
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca le aulee libere in una fascia oraria
     * 
     * Verifica prima la fascia oraria tramite il BookingValidator, e poi 
     * seleziona le aulee che non hanno prenotazioni attive sovrappose alla fascia.
     * 
     * @param[in] date  Giorno della fascia, dal lunedì al sabato e non nel passato
     * @param[in] start     Ora di inzio, compresa tra le 08:00, e le 19:30, con passi di 30 minuti
     * @param[in] end       Ora di fine successiva a quella di start
     * 
     * @return  Lista delle aulee disponibili, ordinate per codice, può essere vuota.
     * 
     * @throws ValidationException se la fascia non rispetta i vincoli
     */
    public List<Classroom> findAvailableClassrooms(LocalDate date, LocalTime start, LocalTime end) throws ValidationException
    {
        throw new OperationNotSupportedException("Da implementare");
    }

    /**
     * @brief Inserisce una prenotazione singola
     * 
     * @param[in] request I dati inseriti nel modulo
     * 
     * @return La prenotazione registrata, con l'indentificativo generato
     * 
     * @throws ValidationException  Se i dati non rispettano i vincoli
     * @throws ConflictException    Se l'aula è occupata o se il docente è inpegnato nella fascia oraria 
     * @throws PersistanceException Se il salvataggio dell'archivio non va a buon fine
     */
    public Booking addSingle(BookingRequest request) throws ValidationException, ConflictException, PersistanceException
    {
        throw new OperationNotSupportedException("Da implementare");
    }
    
    /**
     * @brief Inserisce una serie di prenotazioni settimanali
     * 
     * Genera un'occorrenza a settimana, nello stesso giorno e nella stessa fascia, 
     * dalla data iniziale fino alla data di fine. Tutte le occorrenze sono verificate prima della registrazione 
     * 
     * @param[in] request Dati inseriti nel modulo
     * 
     * @return Le occorrenze registrare, ordinate per data con lo stesso identificativo di serie.
     * 
     * @throws ValidationException  Se i dati o la data di termine non rispettano i vincoli
     * @throws ConflicetException   Viene lanciata alla prima occorrenza in conflitto per aula o docente 
     * @throws PersistanceException Se il savataggio dell'archivio non riesce
     */
    public List<Booking> addRecurring(BookingRequest request) throws ValidationException, ConflictException, PersistanceException
    {
        throw new OperationNotSupportedException("Da implementare");
    }

    /**
     * @brief Modifica una singola prenotazione o una singola occorrenza 
     * 
     * La prenotazione è sostituita da una nuova istanza con lo stesso identificativo 
     * e lo stesso identificativo di serie. Il controllo dei conflitti esclude la prenotazione stessa
     * 
     * @param[in] id        Identificativo della prenotazione da modificare
     * @param[in] request   Nuovi dati della prenotazione
     * 
     * @return Prenotazione aggiornata
     *
     * @throws IllegalArgumentException Se nessuna prenotazione ha l'identificativo indicato.
     * @throws BookingStartedException  Se la prenotazione è già iniziata o conclusa.
     * @throws ValidationException      Se i nuovi dati non rispettano i vincoli
     * @throws ConflictException        Se l'aula o il docente sono occupati nel nuovo intervallo.
     * @throws PersistenceException     Se il salvataggio dell'archivio non riesce.
     *
     */
    public Booking update(String id, BookingRequest request) 
        throws IllegalArgumentException, BookingStartedException, ValidationException, ConflictException, PersistenceException
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Calcola le nuove occorrenze per la modifica delle successive
     *
     * Serve a mostrare all'operatore quante occorrenze risulteranno prima della conferma.
     * L'archivio non viene modificato.
     *
     * @param id      Identificativo dell'occorrenza da cui parte la modifica
     * @param request Nuovi dati, compresa la data di termine della serie
     *
     * @return Le nuove occorrenze che sostituirebbero quella selezionata e le successive.
     *
     * @throws IllegalArgumentException Se l'identificativo non esiste o la prenotazione
     *                                  non appartiene a una serie.
     * @throws BookingStartedException  Se l'occorrenza selezionata è già iniziata o conclusa.
     * @throws ValidationException      Se i dati non rispettano i vincoli, o se la nuova data
     *                                  non è successiva all'ultima occorrenza non modificata
     */
    public List<Booking> previewFollowing(String id, BookingRequest request)
        throws IllegalArgumentException, BookingStartedException, ValidationException
    {
        throw new OperationNotSupportedException("Da implemenare");
    }

    /**
     * @brief Modifica un'occorrenza e tutte le successive della stessa serie
     *
     * Rimuove l'occorrenza selezionata e le successive non ancora iniziate e registra
     * le nuove occorrenze con nuovi identificativi e lo stesso identificativo di serie.
     * Il controllo dei conflitti esclude le occorrenze sostituite.
     *
     * @param id      Identificativo dell'occorrenza da cui parte la modifica
     * @param request Nuovi dati, compresa la data di termine della serie
     *
     * @return Le nuove occorrenze registrate, ordinate per data.
     *
     * @throws IllegalArgumentException Se l'identificativo non esiste o la prenotazione
     *                                  non appartiene a una serie.
     * @throws BookingStartedException  Se l'occorrenza selezionata è già iniziata o conclusa.
     * @throws ValidationException      Se i dati non rispettano i vincoli o la nuova data non è valida.
     * @throws ConflictException        Alla prima nuova occorrenza in conflitto per aula o docente.
     * @throws PersistenceException     Se il salvataggio dell'archivio non riesce.
     *
     */
    public List<Booking> updateFollowing(String id, BookingRequest request)
        throws BookingStartedException, ValidationException, ConflictException, PersistenceException
    {
        throw new OperationNotSupportedException("Da implementare");
    }

    /**
     * @brief Cancella una prenotazione o una singola occorrenza di una serie
     *
     * @param id Identificativo della prenotazione da cancellare
     *
     * @throws IllegalArgumentException Se nessuna prenotazione ha l'identificativo indicato.
     * @throws BookingStartedException  Se la prenotazione è già iniziata o conclusa
     * @throws PersistenceException     Se il salvataggio dell'archivio non riesce.
     *
     */
    public void delete(String id) throws BookingStartedException, PersistenceException
    {
        throw new OperationNotSupportedException("Da implementare");
    }

    /**
     * @brief Conta le occorrenze coinvolte da una cancellazione o modifica delle successive
     *
     * Il valore è mostrato nella richiesta di conferma. Un risultato pari a 1 indica
     * che non esistono occorrenze successive
     *
     * @param id Identificativo dell'occorrenza selezionata
     *
     * @return Numero di occorrenze della serie non ancora iniziate, a partire da quella
     *         selezionata; 1 se la prenotazione non appartiene a una serie.
     *
     * @throws IllegalArgumentException se nessuna prenotazione ha l'identificativo indicato.
     */
    public int countFollowing(String id)
    {
        throw new OperationNotSupportedException("Da implementare");
    }

    /**
     * @brief Cancella un'occorrenza e tutte le successive della stessa serie
     *
     * @param id Identificativo dell'occorrenza da cui parte la cancellazione
     *
     * @return Numero di occorrenze rimosse.
     *
     * @throws IllegalArgumentException Se l'identificativo non esiste o la prenotazione
     *                                  non appartiene a una serie.
     * @throws BookingStartedException  Se l'occorrenza selezionata è già iniziata o conclusa.
     * @throws PersistenceException     Se il salvataggio dell'archivio non riesce.
     *
     */
    public int deleteFollowing(String id) throws BookingStartedException, PersistanceException
    {
        throw new OperationNotSupportedException("Da implementare");
    }

    /**
     * @brief Restituisce le prenotazioni di un periodo per il calendario
     *
     * @param from Primo giorno del periodo
     * @param to   Ultimo giorno del periodo
     *
     * @return Lista delle prenotazioni, ordinate per data
     *         e ora di inizio; vuota se il periodo non contiene prenotazioni.
     *
     * @throws IllegalArgumentException se to è precedente a from.
     */
    public List<Booking> getBetween(LocalDate from, LocalDate to)
    {
        throw new OperationNotSupportedException("Da implementare");
    }
}
