/**
 * @file Archive.java
 * @brief Archivio in memoria di aule, docenti e prenotazioni, con operazioni di ricerca per identificativo e di copia
 */

package it.unisa.diem.softeng.group23.model;

import it.unisa.diem.softeng.group23.service.ArchiveStore;

import java.util.List;
import java.util.ArrayList;

/**
 * @class Archive
 * @brief Archivio in memoria di aule, docenti e prenotazioni
 *
 * Contiene i dati dell'applicazione e ne consente la ricerca per identificativo.
 * Non applica regole applicative (validazione, conflitti, integrità referenziale), che invece spettano ai servizi.
 * Non accede al file, che spetta al repository di persistenza.
 * Le modifiche sono eseguite solo tramite `ArchiveStore.commit()`, che si serve di `copy()` per ripristinare lo stato precedente se il salvataggio fallisce.
 * I getter restituiscono le liste interne dell'archivio, non copie.
 *
 * @see Classroom
 * @see Lecturer
 * @see Booking
 * @see ArchiveStore
 */
public class Archive 
{
    private List<Classroom> classrooms;     ///< Lista delle aule presenti nell'archivio 
    private List<Lecturer> lecturers;       ///< Lista dei docenti presenti nell'archivio
    private List<Booking> bookings;         ///< Lista delle prenotazioni presenti nell'archivio


    /**
     * @brief Costruttore di default
     * 
     * Crea un'istanza di Archive vuota, inizializzando le collezioni interne vuote
     * in modo da garantire uno stato valido dell'oggetto
     */
    public Archive()
    {
        this.classrooms = new ArrayList<>();
        this.lecturers = new ArrayList<>();
        this.bookings = new ArrayList<>();
    }

    /**
     * @brief Costruttore per l'inizializzazione dell'archivio
     * 
     * Crea un'istanza di Archive popolando le collezioni interne con i dati forniti in ingresso.
     * Le liste ricevute sono copiate: modifiche successive alle liste originali non influiscono sull'archivio.
     * In caso di parametri nulli, le rispettive liste vengono istanziate vuote.
     * 
     * @param[in] classrooms Lista delle aule da salvare nell'archivio
     * @param[in] lecturers  Lista dei docenti da salvare nell'archivio
     * @param[in] bookings   Lista delle prenotazioni da salvare nell'archivio
     */
    public Archive(List<Classroom> classrooms, List<Lecturer> lecturers, List<Booking> bookings)
    {
        this.classrooms = (classrooms == null) ? new ArrayList<>() : new ArrayList<>(classrooms);
        this.lecturers = (lecturers == null) ? new ArrayList<>() : new ArrayList<>(lecturers);
        this.bookings = (bookings == null) ? new ArrayList<>() : new ArrayList<>(bookings);
    }


    /*------------------GETTERS------------------*/


    /**
     * @brief Restituisce la lista delle aule
     * @return Lista interna delle aule. Non una copia
     */
    public List<Classroom> getClassrooms() 
    {
        return classrooms;
    }

    /**
     * @brief Restituisce la lista dei docenti
     * @return Lista interna dei docenti. Non una copia
     */
    public List<Lecturer> getLecturers() 
    {
        return lecturers;
    }

    /**
     * @brief Restituisce la lista delle prenotazioni
     * @return Lista interna delle prenotazioni. Non una copia
     */
    public List<Booking> getBookings() 
    {
        return bookings;
    }


    /*------------------METHODS------------------*/


    /**
     * @brief Cerca un'aula all'interno dell'archivio tramite il suo identificativo
     * 
     * @param[in] id Identificativo univoco dell'aula da ricercare 
     * 
     * @return Oggetto associato al parametro `id` inserito
     * @return `null` Se non è presente alcuna corrispondenza
     */
    public Classroom findClassroom(String id)
    {
        for(Classroom c : classrooms)
        {
            if(c.getId().equals(id))
                return c;
        }

        return null;
    }

    /**
     * @brief Cerca un docente all'interno dell'archivio tramite il suo identificativo
     * 
     * @param[in] id Identificativo univoco del docente da ricercare 
     * 
     * @return Oggetto associato al parametro `id` inserito
     * @return `null` Se non è presente alcuna corrispondenza
     */
    public Lecturer findLecturer(String id)
    {
        for(Lecturer l : lecturers)
        {
            if(l.getId().equals(id))
                return l;
        }

        return null;
    }

    /**
     * @brief Cerca una prenotazione all'interno dell'archivio tramite il suo identificativo
     * 
     * @param[in] id Identificativo univoco della prenotazione da ricercare 
     * 
     * @return Oggetto associato al parametro `id`
     * @return `null` Se non è presente alcuna corrispondenza
     */
    public Booking findBooking(String id)
    {
        for (Booking b : bookings)
        {
            if (b.getId().equals(id))
                return b;
        }
        
        return null;
    }

    /**
     * @brief Crea una copia dell'archivio allo stato corrente
     * 
     * Le liste delle aule e dei docenti vengono copiate così che le modifiche all'originale non
     * influiscano sulla copia. Le prenotazioni, immutabili, sono condivise.
     * 
     * @return Nuova istanza di Archive con gli stessi dati
     */
    public Archive copy()
    {
        List<Classroom> classroomsCopy = new ArrayList<>();
        for (Classroom c : classrooms)
            classroomsCopy.add(new Classroom(c.getId(), c.getCode(), c.getName(), c.getBuilding(), c.getFloor(), c.getCapacity()));

        List<Lecturer> lecturersCopy = new ArrayList<>();
        for (Lecturer l : lecturers)
            lecturersCopy.add(new Lecturer(l.getId(), l.getEmail(), l.getFirstName(), l.getLastName()));

        return new Archive(classroomsCopy, lecturersCopy, bookings);
    }
}