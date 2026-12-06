/**
 * @file    BookingStartedException.java
 * @brief   Definizione dell'eccezione per le operazioni su prenotazioni già iniziate
 */

package it.unisa.diem.softeng.group23.exception;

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
    private final Booking booking;     ///< Prenotazione già iniziata o conclusa su cui si è tentata l'operazione
    
    /**
     * @brief Costruttore della classe
     * @param[in] booking Prenotazione già iniziata o conclusa che non può essere modificata o cancellata
     */
    public BookingStartedException(Booking booking)
    {
        super(null);
        throw new UnsupportedOperationException("Da implementare");
    }


    /*------------------GETTER------------------*/

    
    /**
     * @brief Restituisce i dettagli della prenotazione già iniziata o conclusa oggetto dell'operazione
     * @return Prenotazione già iniziata o conclusa
     */
    public Booking getBooking()
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}