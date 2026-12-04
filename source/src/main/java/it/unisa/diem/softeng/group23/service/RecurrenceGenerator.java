/**
 * @file RecurrenceGenerator.java
 * @brief Definisce il componente per la generazione delle occorrenze di prenotazioni ricorrenti.
 */

package it.unisa.diem.softeng.group23.service;
import java.util.List;
import it.unisa.diem.softeng.group23.model.Booking;

/**
 * @class RecurrenceGenerator
 * @brief Generatore responsabile della creazione delle istanze di prenotazione per una serie ricorrente.
 * 
 * Sulla base dei dati forniti in una BookingRequest, calcola e genera la lista di oggetti Booking 
 * con cadenza settimanale a partire dalla data iniziale fino alla data di termine (seriesEnd) inclusa.
 * 
 * @see BookingRequest
 */
public class RecurrenceGenerator
{
    /**
     * @brief Costruttore di default della classe RecurrenceGenerator.
     */
    public RecurrenceGenerator()
    {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Genera la lista delle prenotazioni della serie su base settimanale.
     * 
     * Esamina i parametri della richiesta di prenotazione (data di inizio, orari e seriesEnd) 
     * e crea la sequenza di istanze Booking associate al medesimo identificativo di serie.
     * 
     * @param[in] request  Oggetto valore (BookingRequest) contenente i dettagli temporali e i dati della prenotazione.
     * @param[in] seriesId Identificativo univoco della serie (seriesId) da associare a ciascuna prenotazione generata.
     * 
     * @return Una lista di oggetti Booking rappresentanti le singole occorrenze della serie.
     */
    public List<Booking> generate(BookingRequest request, String seriesId)
    {
        throw new UnsupportedOperationException("Da implementare");
    }
}
