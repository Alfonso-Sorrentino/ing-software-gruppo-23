/**
 * @file    BookingStartedException.java
 * @brief   Definizione dell'eccezione per le operazioni su prenotazioni già iniziate
 */

package it.unisa.diem.softeng.group23.exception;

import java.time.format.DateTimeFormatter;

import it.unisa.diem.softeng.group23.model.Booking;

/**
 * @class BookingStartedException
 * @brief Una prenotazione già iniziata o conclusa non può essere modificata o cancellata
 *
 * Viene sollevata da `BookingService` quando si tenta di modificare o cancellare una prenotazione
 * che non è più programmata, cioè la cui data e ora di inizio non sono successive al momento corrente. 
 * Modifica e cancellazione riguardano infatti le sole prenotazioni programmate.
 *
 * Indica la prenotazione interessata, così che l'operatore sappia quale prenotazione blocca
 * l'operazione. L'operazione è annullata senza modifiche all'archivio e l'errore è mostrato
 * in una finestra di dialogo.
 *
 * @see AppException
 * @see Booking
 */
public class BookingStartedException extends AppException
{
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");    ///< Formato della data nel messaggio
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");         ///< Formato dell'ora nel messaggio
    
    private final Booking booking;      ///< Prenotazione già iniziata o conclusa su cui si è tentata l'operazione
    
    /**
     * @brief Costruttore della classe
     * 
     * Il messaggio dell'eccezione riporta denominazione, data e ora di inizio e fine della prenotazione.
     * 
     * @param[in] booking Prenotazione già iniziata o conclusa che non può essere modificata o cancellata
     * 
     * @throws IllegalArgumentException Se la prenotazione è nulla
     */
    public BookingStartedException(Booking booking)
    {
        super(describe(booking));
        this.booking = booking;
    }


    /*------------------GETTER------------------*/

    
    /**
     * @brief Restituisce i dettagli della prenotazione già iniziata o conclusa oggetto dell'operazione
     * @return Prenotazione già iniziata o conclusa
     */
    public Booking getBooking()
    {
        return booking;
    }


    /*------------------METHODS------------------*/


    /**
     * @brief Verifica la prenotazione e compone il messaggio dell'eccezione
     * 
     * @param[in] booking Prenotazione già iniziata o conclusa
     * 
     * @throws IllegalArgumentException Se la prenotazione è nulla
     * 
     * @return Messaggio con denominazione, data e ora di inizio e fine della prenotazione
     */
    private static String describe(Booking booking)
    {
        if(booking == null)
            throw new IllegalArgumentException("Booking cannot be null");

        return "La prenotazione \"" + booking.getTitle() + "\" del " + booking.getDate().format(DATE) + " prevista dalle " + booking.getStartTime().format(TIME) + " alle " + booking.getEndTime().format(TIME) + " è già iniziata o conclusa: non può essere modificata o cancellata.";
    }
}