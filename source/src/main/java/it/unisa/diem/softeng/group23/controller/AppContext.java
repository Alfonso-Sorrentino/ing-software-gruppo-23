/**
 * @file AppContext.java
 * @brief Contenitore delle dipendenze condivise dai controller
 */

package it.unisa.diem.softeng.group23.controller;

import it.unisa.diem.softeng.group23.service.ArchiveStore;
import it.unisa.diem.softeng.group23.service.BookingService;
import it.unisa.diem.softeng.group23.service.ClassroomService;
import it.unisa.diem.softeng.group23.service.LecturerService;

import java.nio.file.Path;
import java.time.Clock;

/**
 * @class AppContext
 * @brief Crea i controller dell'interfaccia fornendo loro i servizi di cui hanno bisogno
 *
 * È creato una sola volta da `App` all'avvio, dopo il caricamento dell'archivio, e contiene
 * le uniche istanze dell'`ArchiveStore` e dei servizi. `ViewLoader` lo usa come fabbrica dei
 * controller durante il caricamento dei file FXML: in questo modo i controller ricevono le
 * dipendenze dal costruttore invece di crearle da sé, e tutte le viste lavorano sullo stesso archivio.
 *
 * @see ViewLoader
 * @see App
 */
public class AppContext
{
    private final ArchiveStore store;                   ///< Archivio dei dati dell'applicazione  
    private final ClassroomService classroomService;    ///< Servizio per la gestione delle aule
    private final LecturerService lecturerService;      ///< Servizio per la gestione dei docenti
    private final BookingService bookingService;        ///< Servizio per la gestione delle prenotazioni
    private final Path archiveLocation;                 ///< Percorso del file di archivio, mostrato nella finestra principale
    private final Clock clock;                          ///< Riferimento temporale sull'istante corrente
    
    /**
     * @brief Crea il contesto con le istanze condivise dell'applicazione
     *
     * @param[in] store             Archivio dei dati dell'applicazione
     * @param[in] classroomService  Servizio per la gestione delle aule
     * @param[in] lecturerService   Servizio per la gestione dei docenti
     * @param[in] bookingService    Servizio per la gestione delle prenotazioni
     * @param[in] archiveLocation   Percorso del file di archivio, ottenuto da `ArchiveRepository.getLocation()`
     * @param[in] clock             Riferimento temporale da cui ricavare data e ora correnti
     * 
     * @throws IllegalArgumentException Se almeno uno dei parametri forniti vale `null`
     */
    public AppContext(ArchiveStore store, ClassroomService classroomService, LecturerService lecturerService, BookingService bookingService, Path archiveLocation, Clock clock)
    {
        if(store == null || classroomService == null || lecturerService == null || bookingService == null || archiveLocation == null || clock == null)
            throw new IllegalArgumentException("App Context dependencies cannot be null");

        this.store = store;
        this.classroomService = classroomService;
        this.lecturerService = lecturerService;
        this.bookingService = bookingService;
        this.archiveLocation = archiveLocation;
        this.clock = clock;
    }


    /*------------------METHODS------------------*/


    /**
     * @brief Crea il controller del tipo richiesto dal file FXML
     * 
     * @param[in] type Classe del controller da creare, letta dal file FXML
     * 
     * @throws IllegalArgumentException Se viene ricevuto un controller non appartenente all'applicazione
     * 
     * @return Istanza del controller creato
     */
    public Object createController(Class<?> type)
    {
        if(type == MainController.class)
            return new MainController(store, classroomService, lecturerService, bookingService, archiveLocation);

        if(type == CalendarController.class)
            return new CalendarController(classroomService, bookingService, clock);

        if(type == BookingController.class)
            return new BookingController(bookingService, classroomService, lecturerService, clock);

        if(type == ClassroomController.class)
            return new ClassroomController(classroomService);

        if(type == LecturerController.class)
            return new LecturerController(lecturerService);

        if(type == BookingFormController.class)
            return new BookingFormController(bookingService, classroomService, lecturerService, clock);

        if(type == ClassroomFormController.class)
            return new ClassroomFormController(classroomService);

        if(type == LecturerFormController.class)
            return new LecturerFormController(lecturerService);

        if(type == AvailabilityController.class)
            return new AvailabilityController(bookingService, lecturerService);

        throw new IllegalArgumentException("Unknown controller: " + type.getName());
    }
}