/**
 * @file Booking.java
 * 
 * @brief La classe si occupa della prenotazione singola od occorrenza di una lezione. Determina, inoltre, se è attiva, iniziata o sovrapposta ad un'altra
 */

package it.unisa.diem.softeng.group23.model;

import java.time.*;

public class Booking 
{
    private final String id;        ///< Identificativo dell'occorrenza non modificabile dall'utente
    private String classroomId;     ///< Identificativo dell'aula
    private String lecturerId;      ///< Identificativo del docente
    private String seriesId;        ///< Identificativo della serie
    private ActivityType type;      ///< Tipo di attività che viene svolta nell'occorrenza
    private String title;           ///< Titolo dell'attività svolta nell'occorrenza
    private LocalDate date;         ///< Data dell'occorrenza
    private LocalTime startTime;    ///< Ora di inizio dell'occorrenza
    private LocalTime endTime;      ///< Ora di fine dell'occorrenza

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
    public Booking(String id, String classroomId, String lecturerId, String seriesId, ActivityType type, String title, LocalDate date, LocalTime startTime, LocalTime endTime){}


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
    public Booking(String id, String classroomId, String lecturerId, ActivityType type, String title, LocalDate date, LocalTime startTime, LocalTime endTime){}


/*------------------GETTER------------------*/


    /**
     * @brief Restituisce l'identificativo univoco della prenotazione.
     * 
     * @return L'ID della prenotazione come String.
     */
    public String getId()
    {

    }

    /**
     * @brief Restituisce l'identificativo dell'aula associata.
     * 
     * @return L'ID dell'aula (Classroom) come String.
     */
    public String getClassroomId()
    {

    }

    /**
     * @brief Restituisce l'identificativo del docente associato.
     * 
     * @return L'ID del docente (Lecturer) come String.
     */
    public String getLecturerId()
    {

    }

    /**
     * @brief Restituisce l'identificativo della serie di prenotazioni a cui appartiene l'evento.
     * 
     * @return L'ID della serie come String, oppure null se la prenotazione non appartiene a una serie.
     */
    public String getSeriesId()
    {

    }

    /**
     * @brief Restituisce la tipologia di attività prevista.
     * 
     * @return Il tipo di attività svolta sotto forma di valore enum ActivityType.
     */
    public ActivityType getType()
    {

    }

    /**
     * @brief Restituisce il titolo o la denominazione dell'attività.
     * 
     * @return Il titolo dell'attività come String.
     */
    public String getTitle()
    {

    }

    /**
     * @brief Restituisce la data di svolgimento dell'attività.
     * 
     * @return La data stabilita come istanza di LocalDate.
     */
    public LocalDate getDate()
    {

    }

    /**
     * @brief Getter per gli attributi privati date e startTime
     * 
     * @return Ritorna data e ora di inizio dell'occorrenza
     */
    public LocalDateTime getStartDateTime()
    {

    }    


    /**
     * @brief Getter per gli attributi privati date e endTime
     * 
     * @return Ritorna data e ora di fine dell'occorrenza
     */
    public LocalDateTime getEndDateTime()
    {

    }


/*------------------METHODS------------------*/    


    /**
     * @brief Verifica se l'occorrenza è conclusa
     * 
     * @param[in] now Data e ora del momento in cui è invocato il metodo
     * 
     * @return Ritorna true se è l'occorrenza si è conclusa, altrimenti false
     */
    public boolean isConcluded(LocalDateTime now){}


    /**
     * @brief Verifica se l'occorrenza è iniziata
     * 
     * 
     * @param now Data e ora del momento in cui è invocato il metodo
     * 
     * 
     * @return Ritorna true se è l'occorrenza è iniziata, altrimenti false
     */
    public boolean hasStarted(LocalDateTime now){}


    /**
     * @brief Verifica se la occorrenza si sovrappone temporalmente a un'altra.
     * 
     * 
     * @param[in] date  Data da confrontare
     * @param[in] start Ora di inzio da confrontare
     * @param[in] end   Ora di fine da confrontare
     * 
     * 
     * @return Ritorna true se le due fasce orarie si sovrappongono
     */
    public boolean overlaps(LocalDate date, LocalTime start, LocalTime end){}


    /**
     * @brief Verifica se l'occorrenza è ricorrente
     * 
     * 
     * @return Ritorna true se è ricorrente
     */
    public boolean isRecurring(){}


    /**
     * @brief Verifica se due occorrenze sono uguali tramite l'identificativo, ovvero l'attributo id
     * 
     * 
     * @param[in] other Occorrenza da confrontare
     * 
     * 
     * @return Un intero negativo se l'id di questa occorrenza precede lessicograficamente quello di other,
     *         0 se i due id sono uguali, 
     *         un intero positivo se l'id di questa occorrenza segue quello di other.
     */
    public int compareTo(Booking other){}


}
