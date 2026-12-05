/**
 * @file AppContext.java
 * 
 * @brief Definizione del contesto applicativo condiviso
 */
package it.unisa.diem.softeng.group23.controller;

import java.time.Clock;

public class AppContext
{
    private final ArchiveStore store;                   ///< Archivio dei dati dell'applicazione  
    private final ClassroomService classroomService;    ///< Servizio per la gestione delle aula
    private final LecturerService lecturerService;      ///< Servizio per la gestione dei docenti
    private final BookingService bookingService;        ///< Servizio per la gestione delle prenotazioni
    private final Clock clock;                          ///< Orologio di riferimento dell'applicazione
    
    /**
     * @brief Costruttore
     *
     * @param[in] store Archivio dei dati dell'applicazione
     * @param[in] classroomService Servizio per la gestione delle aule
     * @param[in] lecturerService Servizio per la gestione dei docenti
     * @param[in] bookingService Servizio per la gestione delle prenotazioni
     * @param[in] clock Orologio di riferimento dell'applicazione
     */
    public AppContext(ArchiveStore store, ClassroomService classroomService, LecturerService lecturerService, BookingService bookingService, Clock clock)
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Crea il controller del tipo indicato
     *
     * @param[in] type Classe del controller da creare
     * 
     * @return Istanza del controller creato
     */
    public Object createController(Class<?> type)
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}
