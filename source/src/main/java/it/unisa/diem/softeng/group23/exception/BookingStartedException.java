/**
 * @file    BookingStartedException.java
 * @brief   Definizione dell'eccezione per le operazioni su prenotazioni già iniziate.
 */

package it.unisa.diem.softeng.group23.exception;

import it.unisa.diem.softeng.group23.model.Booking;

/**
 * @class   BookingStartedException
 * @brief   Una prenotazione già iniziata non può essere modificata o cancellata.
 *
 * Viene sollevata quando si tenta di modificare o cancellare una
 * prenotazione la cui data e ora di inizio sono già trascorse. Indica la
 * prenotazione interessata, così che l'operatore sappia quale occorrenza
 * blocca l'operazione.
 *
 * @see     AppException
 * @see     Booking
 */
public class BookingStartedException extends AppException
{
    private final Booking booking; ///< Prenotazione già iniziata oggetto dell'operazione

    /**
     * @brief Costruttore della classe
     *
     * @param[in] booking Prenotazione già iniziata che non può essere modificata o cancellata.
     */
    public BookingStartedException(Booking booking)
    {
        super(null);
        throw new UnsupportedOperationException("Da implementare");
    }


    /*------------------GETTER------------------*/

    
    /**
     * @brief Restituisce i dettagli della prenotazione già iniziata oggetto dell'operazione
     * @return Prenotazione già iniziata oggetto dell'operazione.
     */
    public Booking getBooking()
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}