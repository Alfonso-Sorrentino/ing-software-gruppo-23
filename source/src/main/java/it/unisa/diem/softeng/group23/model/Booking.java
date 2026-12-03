package it.unisa.diem.softeng.group23.model;

import java.time.*;
/**
 * 
 * Booking
 * 
 * @file Booking.java
 * 
 * @brief La classe si occupa della prenotazione singola od occorrenza di una lezione. Determina, inoltre, se è attiva, iniziata o sovrapposta ad un'altra
 */

public class Booking 
{
    private final String id;        ///< Identificativo dell'occorrenza
    private String classroomId;     ///< Identificativo dell'aula
    private String lecturerId;      ///< Identificativo del docente
    private String seriesId;        ///< Identificativo della serie
    private ActivityType type;      ///< Tipo di attività che viene svolta nell'occorrenza
    private String title;           ///< Titolo dell'attività svolta nell'occorrenza
    private LocalDate date;         ///< Data dell'occorrenza
    private LocalTime startTime;    ///< Ora di inizio dell'occorrenza
    private LocalTime endTime;      ///< Ora di fine dell'occorrenza

    /**
     * @brief               Costruttore della classe per occorrenza ricorrente
     * 
     * @param id            Identificativo della prenotazione
     * @param classroomId   Identificativo dell'aula
     * @param lecturerId    Identificativo docente
     * @param seriesId      Identificativo della serie
     * @param type          Tipo di occorrenza che verrà  svolta
     * @param title         Titolo dell'occorrenza
     * @param date          Data dell'occorrenza
     * @param startTime     Orario di inizio dell'occorrenza
     * @param endTime       Orario di fine dell'occorrenza
    */
    public Booking(String id, String classroomId, String lecturerId, String seriesId, ActivityType type, String title, LocalDate date, LocalTime startTime, LocalTime endTime){}


    /**
     * @brief               Costruttore della classe per occorrenza singola
     * 
     * @param id            Identificativo della prenotazione
     * @param classroomId   Identificativo dell'aula
     * @param lecturerId    Identificativo docente
     * @param type          Tipo di occorrenza che verrà  svolta
     * @param title         Titolo dell'occorrenza
     * @param date          Data dell'occorrenza
     * @param startTime     Orario di inizio dell'occorrenza
     * @param endTime       Orario di fine dell'occorrenza
    */
    public Booking(String id, String classroomId, String lecturerId, ActivityType type, String title, LocalDate date, LocalTime startTime, LocalTime endTime){}


    /**
     * @brief               Getter per gli attributi privati date e startTime
     * 
     * @return              Ritorna data e ora di inizio dell'occorrenza
     */
    public LocalDateTime getStartDateTime(){}

    /**
     * @brief               Getter per gli attributi privati date e endTime
     * 
     * @return              Ritorna data e ora di fine dell'occorrenza
     */
    public LocalDateTime getEndDateTime(){}


    /**
     * @brief               Verifica se l'occorrenza è conclusa
     * 
     * 
     * @param now           Data e ora del momento in cui è invocato il metodo
     * 
     * 
     * @return              Ritorna true se è l'occorrenza si è conclusa, altrimenti false
     */
    public boolean isConcluded(LocalDateTime now){}


    /**
     * @brief               Verifica se l'occorrenza è iniziata
     * 
     * 
     * @param now           Data e ora del momento in cui è invocato il metodo
     * 
     * 
     * @return              Ritorna true se è l'occorrenza è iniziata, altrimenti false
     */
    public boolean hasStarted(LocalDateTime now){}


    /**
     * @brief               Verifica se la occorrenza si sovrappone temporalmente a un'altra.
     * 
     * 
     * @param date          Data da confrontare
     * @param start         Ora di inzio da confrontare
     * @param end           Ora di fine da confrontare
     * 
     * 
     * @return              Ritorna true se le due fasce orarie si sovrappongono
     */
    public boolean overlaps(LocalDate date, LocalTime start, LocalTime end){}


    /**
     * @brief               Verifica se l'occorrenza è ricorrente
     * 
     * 
     * @return              Ritorna true se è ricorrente
     */
    public boolean isRecurring(){}


    /**
     * @brief               Verifica se due occorrenze sono uguali tramite l'identificativo, ovvero l'attributo id
     * 
     * 
     * @param other         Occorrenza da confrontare
     * 
     * 
     * @return              Un intero negativo se l'id di questa occorrenza precede lessicograficamente quello di other,
     *                      0 se i due id sono uguali, 
     *                      un intero positivo se l'id di questa occorrenza segue quello di other.
     */
    public int compareTo(Booking other){}
}
