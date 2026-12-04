/**
 * @file    Archive.java
 * 
 * @brief   Rappresenta una collezione di aule, docenti e prenotazioni, con operazioni di ricerca  e modifica
*/


package it.unisa.diem.softeng.group23.model;
import java.util.*;

public class Archive 
{
    private List<Classroom> classrooms;     ///< Lista delle aule presenti nell'archivio 
    private List<Lecturer> lecturers;       ///< Lista dei doventi presenti nell'archivio
    private List<Booking> bookings;         ///< Lista delle prenotazioni presenti nell'archivio


    /**
     * @brief Costruttore di default
     * 
     * Crea un'istanza di Archive vuota, inizializzando le collezioni interne vuote
     * in modo da garantire uno stato valido dell'oggetto
    */
    public Archive()
    {

    }

    /**
     * @brief Costruttore per l'inizializzazione dell'archivio
     * 
     * Crea un'isranza di Archive popolando le collezioni interne con i dati forniti in ingresso
     * In caso di paramentri nulli, le rispettive liste vengono instanziate vuote.
     * 
     * @param[in] classrooms   ///> Lista delle classi da salvare nell'archivio
     * @param[in] lecturers    ///> Lista dei docenti da salvare nell'archivio
     * @param[in] bookings     ///> Lista delle prenotazioni da salvare nell'archivio
     * 
    */
    public Archive(List<Classroom> classrooms, List<Lecturer> lecturers, List<Booking> bookings)
    {

    }

    /**
     * @brief Restituisce la lista delle classi
     * 
     * @return Lista degli oggetti classi
     */
    public List<Classroom> getClassrooms() 
    {
        
    }

    /**
     * @brief Restituisce la lista dei docenti
     * 
     * @return lista degli oggetti docenti
     */
    public List<Lecturer> getLecturers() 
    {
        
    }

    /**
     * @brief Restituisce la lista delle prenotazioni
     * 
     * @return lista degli oggetti prenotazioni
     */
    public List<Booking> getBookings() 
    {
        
    }

    /**
     * @brief Cerca un'aula all'interno dell'archivio tramite il suo identificativo
     * 
     * @param[in] id Identificativo univoco della classe da ricercare 
     * 
     * @return Oggetto classe associato al parametro id, o null se non è presente alcuna corrispondenza
     */
    public Classroom findClassroom(String id)
    {

    }

    /**
     * @brief Cerca un docente all'interno dell'archivio tramite il suo identificativo
     * 
     * @param[in] id Identificativo univoco del docente da ricercare 
     * 
     * @return Oggetto docente associato al parametro id, o null se non è presente alcuna corrispondenza
     */
    public Lecturer findLecturer(String id)
    {

    }

    /**
     * @brief Cerca una prenotazione all'interno dell'archivio tramite il suo identificativo
     * 
     * @param[in] id Identificativo univoco della prenotazione da ricercare 
     * 
     * @return Oggetto prenotazione associato al parametro id, o null se non è presente alcuna corrispondenza
     */
    public Booking findBooking(String id)
    {

    }

    /**
     * @brief Crea una copia dell'archivio allo stato corrente
     *  
     * @return Nuova istanza di Archive con gli stessi elementi
     */
    public Archive copy()
    {

    }
}
