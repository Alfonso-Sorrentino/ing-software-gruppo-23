/**
 * @file ReferentialIntegrityException.java
 * @brief Definizione dell'eccezione per la violazione dell'integrità referenziale
 */

package it.unisa.diem.softeng.group23.exception;

/**
 * @class ReferentialIntegrityException
 * @brief Eccezione sollevata quando un'aula o un docente non può essere cancellato a causa di prenotazioni attive a suo carico
 *
 * Viene sollevata da `ClassroomService` e da `LecturerService` quando si tenta di cancellare un'aula
 * o un docente associato ad almeno una prenotazione attiva, cioè programmata o in corso. 
 * Indica il numero di prenotazioni attive, così che l'operatore sappia quante devono essere cancellate
 * prima di poter procedere.
 * L'operazione è annullata senza modifiche all'archivio e l'errore è mostrato in una finestra di dialogo.
 *
 * @see AppException
 */
public class ReferentialIntegrityException extends AppException
{
    private final int activeBookings;       ///< Numero di prenotazioni attive che impediscono la cancellazione


    /**
     * @brief Costruttore della classe
     * @param[in] activeBookings  Numero di prenotazioni attive associate all'aula o al docente
     */
    public ReferentialIntegrityException(int activeBookings)
    {
        super("Impossibile eliminare: " + (activeBookings == 1 ? "è presente 1 prenotazione attiva" : "sono presenti " + activeBookings + " prenotazioni attive") + ". Cancellarle prima di procedere.");
        this.activeBookings = activeBookings;
    }


    /*------------------GETTER------------------*/


    /**
     * @brief Restituisce il numero di prenotazioni attive
     * @return Numero di prenotazioni attive che impediscono la cancellazione
     */
    public int getActiveBookings()
    {
        return activeBookings;
    }
}