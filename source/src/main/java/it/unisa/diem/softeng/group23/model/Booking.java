/**
 * @file Booking.java
 * @brief Prenotazione di un'aula, singola od occorrenza di una serie ricorrente, con la verifica del suo stato e delle sovrapposizioni
 */

package it.unisa.diem.softeng.group23.model;

import it.unisa.diem.softeng.group23.validation.BookingValidator;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

/**
 * @class Booking
 * @brief Prenotazione di un'aula da parte di un docente in una fascia oraria di un giorno
 *
 * È una prenotazione singola (`seriesId = null`) oppure un'occorrenza di una serie ricorrente (`seriesId != null`).
 * La classe è immutabile: La classe è immutabile: la modifica di una singola prenotazione crea una nuova istanza con lo stesso `id` e lo stesso `seriesId`,
 * mentre la modifica delle occorrenze successive crea nuove istanze con nuovi `id` e lo stesso `seriesId`.
 * Aula e docente sono referenziati tramite id.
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
        this.id = id;
        this.classroomId = classroomId;
        this.lecturerId = lecturerId;
        this.type = type;
        this.title = title;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.seriesId = null;
    }
    
    /**
     * @brief Costruttore della classe per occorrenza ricorrente
     * 
     * @param[in] id            Identificativo della prenotazione
     * @param[in] classroomId   Identificativo dell'aula
     * @param[in] lecturerId    Identificativo docente
     * @param[in] type          Tipo di occorrenza che verrà  svolta
     * @param[in] title         Titolo dell'occorrenza
     * @param[in] date          Data dell'occorrenza
     * @param[in] startTime     Orario di inizio dell'occorrenza
     * @param[in] endTime       Orario di fine dell'occorrenza
     * @param[in] seriesId      Identificativo della serie
    */
    public Booking(String id, String classroomId, String lecturerId, ActivityType type, String title, LocalDate date, LocalTime startTime, LocalTime endTime, String seriesId)
    {
        this.id = id;
        this.classroomId = classroomId;
        this.lecturerId = lecturerId;
        this.type = type;
        this.title = title;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.seriesId = seriesId;
    }


    /*------------------GETTER------------------*/


    /**
     * @brief Restituisce l'identificativo univoco della prenotazione.
     * @return ID della prenotazione
     */
    public String getId()
    {
        return id;
    }

    /**
     * @brief Restituisce l'identificativo dell'aula associata.
     * @return ID dell'aula prenotata
     */
    public String getClassroomId()
    {
        return classroomId;
    }

    /**
     * @brief Restituisce l'identificativo del docente associato.
     * @return ID del docente responsabile
     */
    public String getLecturerId()
    {
        return lecturerId;
    }

    /**
     * @brief Restituisce la tipologia di attività prevista.
     * @return Attività prevista
     */
    public ActivityType getType()
    {
        return type;
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     * @return Denominazione dell'attività  
     */
    public String getTitle()
    {
        return title;
    }

    /**
     * @brief Restituisce la data di svolgimento dell'occorrenza.
     * 
     * Per una prenotazione ricorrente ogni occorrenza ha la propria data.
     * 
     * @return Data dell'occorrenza
     */
    public LocalDate getDate()
    {
        return date;
    }

    /**
     * @brief Restituisce l'ora di inizio della prenotazione
     * @return Inizio della prenotazione
     */
    public LocalTime getStartTime()
    {
        return startTime;
    }

    /**
     * @brief Restituisce l'ora di termine della prenotazione
     * @return Fine della prenotazione
     */
    public LocalTime getEndTime()
    {
        return endTime;
    } 

    /**
     * @brief Restituisce l'identificativo della serie di prenotazioni a cui appartiene l'evento.
     * @return ID della serie. Restituisce `null` se la prenotazione non appartiene a una serie
     */
    public String getSeriesId()
    {
        return seriesId;
    }
    
    /**
     * @brief Getter per gli attributi privati `date` e `startTime`
     * @return Ritorna data e ora di inizio dell'occorrenza
     */
    public LocalDateTime getStartDateTime()
    {
        return LocalDateTime.of(date, startTime);
    }    
    
    /**
     * @brief Getter per gli attributi privati `date` e `endTime`
     * @return Ritorna data e ora di fine dell'occorrenza
     */
    public LocalDateTime getEndDateTime()
    {
       return LocalDateTime.of(date, endTime);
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
        return now.isEqual(getEndDateTime()) || now.isAfter(getEndDateTime());
    }

    /**
     * @brief Verifica se l'occorrenza è iniziata
     * 
     * @param[in] now Data e ora dell'istante attuale
     * 
     * @return `true` se è l'occorrenza è iniziata, `false` altrimenti
     */
    public boolean hasStarted(LocalDateTime now)
    {
        return now.isEqual(getStartDateTime()) || now.isAfter(getStartDateTime());
    }

    /**
     * @brief Verifica se la occorrenza si sovrappone temporalmente a un'altra. 
     * 
     * @param[in] date      Data da confrontare
     * @param[in] startTime Ora di inzio da confrontare
     * @param[in] endTime   Ora di fine da confrontare
     * 
     * @return `true` se le due fasce orarie si sovrappongono, `false` altrimenti
     */
    public boolean overlaps(LocalDate date, LocalTime startTime, LocalTime endTime)
    {
        return this.date.isEqual(date) && this.startTime.isBefore(endTime) && startTime.isBefore(this.endTime);
    }

    /**
     * @brief Verifica se la prenotazione appartiene ad una serie
     * @return `true` se è una prenotazinoe ricorrente
     */
    public boolean isRecurring()
    {
        return seriesId != null;
    }

    /**
     * @brief Confronta la prenotazione con un'altra per l'ordinamento cronologico
     * 
     * Ordina per data e ora di inizio. A parità, viene valutato l'identificativo secondo l'ordine lessicografico.
     * 
     * @param[in] other Prenotazione con cui effettuare il confronto
     * 
     * @return <0 se questa prenotazione precede `other`
     * @return =0 le due prenotazioni hanno lo stesso id
     * @return >0 se questa prenotazione segue `other`
     */
    @Override 
    public int compareTo(Booking other)
    {
        if(this == other)
            return 0;

        if(other == null)
            return -1;

        int result = this.getStartDateTime().compareTo(other.getStartDateTime());
        if(result == 0)
            return this.id.compareToIgnoreCase(other.getId());

        return result;
    }
}