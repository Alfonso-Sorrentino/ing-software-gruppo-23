/**
 * @file BookingRequest.java
 * @brief Definisce il value object BookingRequest per l'acquisizione dei dati di una prenotazione.
 */

package it.unisa.diem.softeng.group23.input;

import it.unisa.diem.softeng.group23.model.ActivityType;
import it.unisa.diem.softeng.group23.service.BookingService;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * @class BookingRequest
 * @brief Dati di una prenotazione, singola o ricorrente, così come inseriti nel modulo
 *
 * Value object immutabile passato dal controller ai servizi e a BookingValidator.
 * I valori non sono ancora validati: la verifica dei campi obbligatori, del giorno,
 * della fascia oraria e della data di termine della serie spetta a BookingValidator.
 * La fascia oraria è [start, end): l'orario di fine è escluso.
 *
 * La richiesta è ricorrente se seriesEnd non è `null`: in tal caso la serie contiene
 * un'occorrenza settimanale dalla data iniziale alla data di termine inclusa.
 * Gli identificativi della prenotazione e della serie non sono inclusi, perché sono generati dal servizio.
 *
 * @see BookingValidator
 * @see BookingService
 */
public class BookingRequest
{
    private final String classoroomId;      ///< Identificativo dell'aula prenotata
    private final String LecturerId;        ///< Identificativo del docente responsabile
    private final ActivityType type;        ///< Tipo di attività della prenotazione
    private final String title;             ///< Denominazione dell'attività svolta
    private final LocalDate date;           ///< Data della prenotazione - Della prima occorrenza per prenotazione ricorrente
    private final LocalTime startTime;      ///< Orario di inizio della prenotazione
    private final LocalTime endTime;        ///< Orario di fine della prenotazione
    private final LocalDate seriesEnd;      ///< Data termine della serie


    /**
     * @brief Costruttore per la richiesta di una prenotazione singola
     * 
     * La data di termine della serie è impostata a `null`.
     * 
     * @param[in] classoroomId  Identificativo dell'aula
     * @param[in] lecturerId    Identificativo del docente
     * @param[in] type          Tipo di attività
     * @param[in] title         Denominazione dell'attività
     * @param[in] date          Data della prenotazione
     * @param[in] startTime     Orario inizio prenotazione
     * @param[in] endTime       Orario fine prenotazione
     */
    public BookingRequest(String classoroomId, String lecturerId, ActivityType type, String title, LocalDate date, LocalTime startTime, LocalTime endTime)
    {
        throw new UnsupportedOperationException("Da implementare");
    }   

    /**
     * @brief Costruttore per la richiesta di una prenotazione ricorrente
     * 
     * @param[in] classoroomId  Identificativo dell'aula
     * @param[in] lecturerId    Identificativo del docente
     * @param[in] type          Tipo di attività
     * @param[in] title         Denominazione dell'attività
     * @param[in] date          Data della prenotazione
     * @param[in] startTime     Orario inizio prenotazione
     * @param[in] endTime       Orario fine prenotazione
     * @param[in] seriesEnd     Data di fine della prenotazione ricorrente
     */
    public BookingRequest(String classoroomId, String lecturerId, ActivityType type, String title, LocalDate date, LocalTime startTime, LocalTime endTime, LocalDate seriesEnd)
    {
        throw new UnsupportedOperationException("Da implementare");
    }


    /*------------------GETTER------------------*/ 


    /**
     * @brief Restituisce l'identificativo del docente
     * @return Identificativo del docente
     */
    public String getClassoroomId()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'identificativo dell'aula
     * @return Identificativo dell'aula
     */
    public String getLecturerId()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il tipo dell'attività
     * @return Tipo dell'attività da svolgere
     */
    public ActivityType getType()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la denominazione dell'attività
     * @return Denominazione dell'attività
     */
    public String getTitle()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la data della prenotazione. Data della prima occorrenza in caso di prenotazione ricorrente.
     * @return Data della prenotazione
     */
    public LocalDate getDate()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'orario di inizio della prenotazione
     * @return Orario di inizio della prenotazione
     */
    public LocalTime getStartTime()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'orario di fine della prenotazione 
     * @return Orario di fine della prenotazione
     */
    public LocalTime getEndTime()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la data di fine della prenotazione ricorrente
     * @return Data di fine della prenotazione ricorrente
     */
    public LocalDate getSeriesEnd()
    {
        throw new UnsupportedOperationException("Da implementare");
    }


    /*------------------METHODS------------------*/ 
    

    /**
     * @brief Verifica se la richiesta riguarda una serie ricorrente
     * @return `true` Se la data di termine della serie non è `null`, altrimenti `false`
     */
    public boolean isRecurring()
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}