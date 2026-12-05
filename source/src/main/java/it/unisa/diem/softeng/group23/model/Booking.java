/**
 * @file Booking.java
 * 
 * @brief Prenotazione di un'aula, singola od occorrenza di una serie ricorrente, con la verifica del suo stato e delle sovrapposizioni
 */

package it.unisa.diem.softeng.group23.model;

import it.unisa.diem.softeng.group23.validation.BookingValidator;
import java.time.*;

/**
 * @class Booking
 * @brief Prenotazione di un'aula da parte di un docente in una fascia oraria di un giorno
 *
 * È una prenotazione singola (`seriesId = null`) oppure un'occorrenza di una serie ricorrente (`seriesId != null`).
 * La classe è immutabile: una modifica crea una nuova istanza con lo stesso `id` e lo stesso `seriesId`. Aula e docente sono referenziati tramite id.
 *
 * La fascia oraria è l'intervallo [`startTime`, `endTime`), chiuso a sinistra e aperto a destra: due fasce adiacenti non si sovrappongono.
 * Lo stato della prenotazione non è memorizzato ma derivato dall'istante passato ai metodi `hasStarted()` e `isConcluded()`.
 * Una prenotazione è attiva finché non è conclusa.
 * I dati si assumono già validati da {@link BookingValidator}: la classe non effettua controlli.
 *
 * L'ordinamento naturale è cronologico (compareTo).
 *
 * @see ActivityType
 */
public class Booking implements Comparable<Booking>
{
    private final String id;                ///< Identificativo dell'occorrenza non modificabile dall'utente
    private final String classroomId;       ///< Identificativo dell'aula
    private final String lecturerId;        ///< Identificativo del docente
    private final ActivityType type;        ///< Tipo di attività che viene svolta nell'occorrenza
    private final String title;             ///< Titolo dell'attività svolta nell'occorrenza
    private final LocalDate date;           ///< Data dell'occorrenza
    private final LocalTime startTime;      ///< Ora di inizio dell'occorrenza
    private final LocalTime endTime;        ///< Ora di fine dell'occorrenza
    private final String seriesId;          ///< Identificativo della serie

    
    /**
     * @brief Costruttore della classe per occorrenza singola
     * 
     * @param[in] id            Identificativo della prenotazione
     * @param[in] classroomId   Identificativo dell'aula
     * @param[in] lecturerId    Identificativo docente
     * @param[in] type          Tipo di occorrenza che verrà  svolta
     * @param[in] title         Titolo dell'occorrenza
     * @param[in] date          Data dell'occorrenza
     * @param[in] startTime     Orario di inizio dell'occorrenza
     * @param[in] endTime       Orario di fine dell'occorrenza
    */
    public Booking(String id, String classroomId, String lecturerId, ActivityType type, String title, LocalDate date, LocalTime startTime, LocalTime endTime)
    {
        throw new UnsupportedOperationException("Da implementare");
    }
    
    /**
     * @brief Costruttore della classe per occorrenza ricorrente
     * 
     * @param[in] id            Identificativo della prenotazione
     * @param[in] classroomId   Identificativo dell'aula
     * @param[in] lecturerId    Identificativo docente
     * @param[in] seriesId      Identificativo della serie
     * @param[in] type          Tipo di occorrenza che verrà  svolta
     * @param[in] title         Titolo dell'occorrenza
     * @param[in] date          Data dell'occorrenza
     * @param[in] startTime     Orario di inizio dell'occorrenza
     * @param[in] endTime       Orario di fine dell'occorrenza
    */
    public Booking(String id, String classroomId, String lecturerId, String seriesId, ActivityType type, String title, LocalDate date, LocalTime startTime, LocalTime endTime)
    {
        throw new UnsupportedOperationException("Da implementare");
    }


    /*------------------GETTER------------------*/


    /**
     * @brief Restituisce l'identificativo univoco della prenotazione.
     * @return ID della prenotazione
     */
    public String getId()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'identificativo dell'aula associata.
     * @return ID dell'aula prenotata
     */
    public String getClassroomId()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'identificativo del docente associato.
     * @return ID del docente responsabile
     */
    public String getLecturerId()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la tipologia di attività prevista.
     * @return Attività prevista
     */
    public ActivityType getType()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     * @return Denominazione dell'attività  
     */
    public String getTitle()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la data di svolgimento dell'attività.
     * 
     * Per una prenotazione ricorrente restuisce la data della prima occorrenza
     * 
     * @return Data schedulata per la prenotazione
     */
    public LocalDate getDate()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'ora di inizio della prenotazione
     * @return Inizio della prenotazione
     */
    public LocalTime getStartTime()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'ora di termine della prenotazione
     * @return Fine della prenotazione
     */
    public LocalTime getEndTime()
    {
        throw new UnsupportedOperationException("Da implementare");
    } 

    /**
     * @brief Restituisce l'identificativo della serie di prenotazioni a cui appartiene l'evento.
     * @return ID della serie. Restituisce `null` se la prenotazione non appartiene a una serie
     */
    public String getSeriesId()
    {
        throw new UnsupportedOperationException("Da implementare");
    }
    
    /**
     * @brief Getter per gli attributi privati `date` e `startTime`
     * @return Ritorna data e ora di inizio dell'occorrenza
     */
    public LocalDateTime getStartDateTime()
    {
       throw new UnsupportedOperationException("Da implementare");
    }    
    
    /**
     * @brief Getter per gli attributi privati `date` e `endTime`
     * @return Ritorna data e ora di fine dell'occorrenza
     */
    public LocalDateTime getEndDateTime()
    {
       throw new UnsupportedOperationException("Da implementare");
    }
    
    
    /*------------------METHODS------------------*/    


    /**
     * @brief Verifica se l'occorrenza è conclusa
     * 
     * @param[in] now Data e ora dell'istante attuale
     * 
     * @return `true` se è l'occorrenza si è conclusa, altrimenti `false`
     */
    public boolean isConcluded(LocalDateTime now)
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica se l'occorrenza è iniziata
     * 
     * @param[in] now Data e ora dell'istante attuale
     * 
     * @return `true` se è l'occorrenza è iniziata, altrimenti `false`
     */
    public boolean hasStarted(LocalDateTime now)
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica se la occorrenza si sovrappone temporalmente a un'altra. 
     * 
     * @param[in] date      Data da confrontare
     * @param[in] startTime Ora di inzio da confrontare
     * @param[in] endTime   Ora di fine da confrontare
     * 
     * @return `true` se le due fasce orarie si sovrappongono
     */
    public boolean overlaps(LocalDate date, LocalTime startTime, LocalTime endTime)
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica se la prenotazione appartiene ad una serie
     * @return `true` se è una prenotazinoe ricorrente
     */
    public boolean isRecurring()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Confronta la prenotazione con un'altra per l'ordinamento cronologico
     * 
     * Ordina per data e ora di inizio. A parità, viene valutato l'identificativo secondo l'ordine lessicografico.
     * 
     * @param[in] other Prenotazione con cui effettuare il confronto
     * 
     * @return -1 se questa prenotazione precede `other`
     * @return 0 le due prenotazioni hanno lo stesso id
     * @return 1 se questa prenotazione segue `other`
     */
    @Override 
    public int compareTo(Booking other)
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}
