/**
 * @file BookingRequest.java
 * 
 * @brief Definisce il value object BookingRequest per l'acquisizione dei dati di una prenotazione.
 */
package it.unisa.diem.softeng.group23.service;
import java.time.LocalDate;
import java.time.LocalTime;

import it.unisa.diem.softeng.group23.model.ActivityType;

public class BookingRequest
{
    private final String classoroomId;  ///< Identificativo dell'aula prenotata
    private final String LecturerId;    ///< Identificativo del docente che ha prenotato l'aula
    private final ActivityType type;    ///< Tipo di attività della prenotazione
    private final LocalDate date;       ///< Data della prenotazione
    private final LocalTime start;      ///< Orario inizio prenotazione
    private final LocalTime end;        ///< Orario fine prenotazione
    private final LocalDate seriesEnd;  ///< Data fine prenotazione ricorrente


    /**
     * @brief Costruttore del Value Object per l'acquisizione dei dati di una prenotazione singola
     * 
     * @param[in] classoroomId Identificativo dell'aula
     * @param[in] lecturerId Identificativo del docente
     * @param[in] type Tipo di attività
     * @param[in] date Data della prenotazione
     * @param[in] startTime Orario inizio prenotazione
     * @param[in] endTime Orario fine prenotazione
     */
    public BookingRequest(String classoroomId, String lecturerId, ActivityType type, LocalDate date, LocalTime startTime, LocalTime endTime)
    {
        
    }   

    /**
     * @brief Costruttore del Value Object per l'acquisizione dei dati di una prenotazione ricorrente
     * 
     * @param[in] classoroomId Identificativo dell'aula
     * @param[in] lecturerId Identificativo del docente
     * @param[in] type Tipo di attività
     * @param[in] date Data della prenotazione
     * @param[in] startTime Orario inizio prenotazione
     * @param[in] endTime Orario fine prenotazione
     * @param[in] seriesEnd Data di fine della prenotazione ricorrente
     */
    public BookingRequest(String classoroomId, String lecturerId, ActivityType type, LocalDate date, LocalTime startTime, LocalTime endTime, LocalDate seriesEnd)
    {
        
    }


    /**
     * @brief Restituisce l'identificativo del docente
     * 
     * @return Identificativo del docente in formato String
     */
    public String getClassoroomId()
    {
        
    }


    /**
     * @brief Restituisce l'identificativo dell'aula
     * 
     * @return Identificativo dell'aula in formato String
     */
    public String getLecturerId()
    {
        
    }


    /**
     * @brief Restituisce il tipo dell'attività
     * 
     * @return Tipo dell'attività in formato ActivityTipe
     */
    public ActivityType getType()
    {
        
    }


    /**
     * @brief Restituisce la data della prenotazione
     * 
     * @returnin Data della prenotazione in formato LocalDate
     */
    public LocalDate getDate()
    {
        
    }


    /**
     * @brief Restituisce l'orario di inizio della prenotazione
     * 
     * @return Orario di inizio della prenotazione in formato LocalTime
     */
    public LocalTime getStart()
    {
        
    }


    /**
     * @brief Restituisce l'orario di fine della prenotazione
     * 
     * @return Orario di fine della prenotazione in formato LocalTime
     */
    public LocalTime getEnd()
    {
        
    }


    /**
     * @brief Restituisce la data di fine della prenotazione ricorrente
     * 
     * @returnin Data di fine della prenotazione ricorrente in formato LocalDate
     */
    public LocalDate getSeriesEnd()
    {
        
    }


    
}
